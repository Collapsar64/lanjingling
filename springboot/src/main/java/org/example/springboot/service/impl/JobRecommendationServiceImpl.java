package org.example.springboot.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.example.springboot.common.enums.ActionType;
import org.example.springboot.dto.JobBriefInfoDTO;
import org.example.springboot.entity.Job;
import org.example.springboot.entity.Seeker;
import org.example.springboot.entity.SeekerAction;
import org.example.springboot.entity.SimilarSeeker;
import org.example.springboot.mapper.JobMapper;
import org.example.springboot.mapper.SeekerActionMapper;
import org.example.springboot.service.JobRecommendationService;
import org.example.springboot.service.JobService;
import org.example.springboot.service.SeekerService;
import org.example.springboot.service.SeekerSimilarityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class JobRecommendationServiceImpl implements JobRecommendationService {
    @Autowired
    private SeekerService seekerService;
    @Autowired
    private JobService jobService;
    @Autowired
    private SeekerSimilarityService seekerSimilarityService;
    @Autowired
    private SeekerActionMapper seekerActionMapper;


    @Override
    public List<Job> recommendJobs(Integer seekerId, int topN) {
        // 1. 获取推荐职位
        List<Job> recommendedJobs = getRecommendedJobs(seekerId, topN);

        // 2. 获取其他职位作为补充
        List<Job> otherJobs = getOtherJobs(seekerId, recommendedJobs);

        // 3. 合并结果
        List<Job> result = new ArrayList<>();
        result.addAll(recommendedJobs);
        result.addAll(otherJobs);

        return result;
    }

    private List<Job> getRecommendedJobs(Integer seekerId, int topN) {
        // 原有推荐逻辑
        List<Seeker> allSeekers = seekerService.listAll();
        List<SimilarSeeker> similarSeekers = findSimilarSeekers(seekerId, allSeekers, 10);
        Set<Integer> recommendedJobIds = findRecommendedJobs(seekerId, similarSeekers);

        List<Job> recommendedJobs = new ArrayList<>();
        for(Integer id : recommendedJobIds) {
            recommendedJobs.add(jobService.getById(id));
        }

        sortJobsByRecommendationScore(recommendedJobs, similarSeekers);
        return recommendedJobs.stream().limit(topN).collect(Collectors.toList());
    }

    private List<Job> getOtherJobs(Integer seekerId, List<Job> recommendedJobs) {
        // 获取所有职位ID
        Set<Integer> recommendedIds = recommendedJobs.stream()
                .map(Job::getJobId)
                .collect(Collectors.toSet());

        // 获取用户已接触的职位ID
        Set<Integer> interactedIds = seekerActionMapper.selectBySeekerId(seekerId).stream()
                .map(SeekerAction::getJobId)
                .collect(Collectors.toSet());

        // 查询其他职位(排除已推荐和已接触的)
        List<Job> otherJobs = new ArrayList<>(jobService.listAll().stream()
                .filter(job -> !recommendedIds.contains(job.getJobId()))
                .filter(job -> !interactedIds.contains(job.getJobId()))
                .toList());

        // 可以按发布时间或其他规则排序
        otherJobs.sort(Comparator.comparing(Job::getCreatedAt).reversed());

        return otherJobs;
    }

    @Override
    public List<SimilarSeeker> findSimilarSeekers(Integer targetSeekerId, List<Seeker> allSeekers, int topK) {
        List<SimilarSeeker> similarSeekers = new ArrayList<>();

        for (Seeker seeker : allSeekers) {
            if (seeker.getSeekerId().equals(targetSeekerId)) {
                continue; // 跳过自己
            }

            double similarity = seekerSimilarityService.calculateSimilarity(targetSeekerId, seeker.getSeekerId());
            similarSeekers.add(new SimilarSeeker(seeker.getSeekerId(), similarity));
        }

        // 按相似度降序排序并返回TopK
        return similarSeekers.stream()
                .sorted(Comparator.comparing(SimilarSeeker::getSimilarity).reversed())
                .limit(topK)
                .collect(Collectors.toList());
    }

    @Override
    public Set<Integer> findRecommendedJobs(Integer targetSeekerId, List<SimilarSeeker> similarSeekers) {
        // 获取目标用户已经接触过的工作
        Set<Integer> targetSeekerJobIds = seekerActionMapper.selectBySeekerId(targetSeekerId).stream()
                .map(SeekerAction::getJobId)
                .collect(Collectors.toSet());

        // 获取相似用户喜欢的工作
        Set<Integer> recommendedJobIds = new HashSet<>();
        for (SimilarSeeker similarSeeker : similarSeekers) {
            List<SeekerAction> actions = seekerActionMapper.selectBySeekerId(similarSeeker.getSeekerId());

            for (SeekerAction action : actions) {
                // 只考虑投递行为或者高点击(实际项目中可以更复杂)
                if (action.getActionType().equals(ActionType.APPLY) || (action.getActionType().equals(ActionType.CLICK) && !targetSeekerJobIds.contains(action.getJobId()))) {
                    recommendedJobIds.add(action.getJobId());
                }
            }
        }

        // 移除目标用户已经接触过的工作
        recommendedJobIds.removeAll(targetSeekerJobIds);

        return recommendedJobIds;
    }

    @Override
    public void sortJobsByRecommendationScore(List<Job> jobs, List<SimilarSeeker> similarSeekers) {
        // 构建用户ID到相似度的映射
        Map<Integer, Double> seekerSimilarityMap = similarSeekers.stream()
                .collect(Collectors.toMap(SimilarSeeker::getSeekerId, SimilarSeeker::getSimilarity));

        // 为每个工作计算推荐分数
        Map<Integer, Double> jobScores = new HashMap<>();
        for (Job job : jobs) {
            // 获取所有对该工作有行为的相似用户
            List<SeekerAction> actions = seekerActionMapper.selectByJobId(job.getJobId());

            double score = 0.0;
            for (SeekerAction action : actions) {
                Integer seekerId = action.getSeekerId();
                if (seekerSimilarityMap.containsKey(seekerId)) {
                    // 分数 = 用户相似度 * 行为权重(投递权重更高)
                    double actionWeight = action.getActionType().equals(ActionType.APPLY) ? 2.0 : 1.0;
                    score += seekerSimilarityMap.get(seekerId) * actionWeight;
                }
            }

            jobScores.put(job.getJobId(), score);
        }

        // 根据分数排序工作
        jobs.sort((j1, j2) -> {
            double score1 = jobScores.getOrDefault(j1.getJobId(), 0.0);
            double score2 = jobScores.getOrDefault(j2.getJobId(), 0.0);
            return Double.compare(score2, score1); // 降序
        });
    }

    @Override
    public PageInfo<JobBriefInfoDTO> pageJobBriefInfoRecommend(Integer seekerId, int topN,Integer pageNum, Integer pageSize) {
        List<Job> recommendList = this.recommendJobs(seekerId, topN);
        List<Integer> ids = recommendList.stream()
                .map(Job::getJobId)
                .collect(Collectors.toList());
        PageHelper.startPage(pageNum, pageSize);
        List<JobBriefInfoDTO> list = jobService.selectByIds(ids);
        return PageInfo.of(list);
    }
}
