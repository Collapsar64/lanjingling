package org.example.springboot.service;

import com.github.pagehelper.PageInfo;
import org.example.springboot.dto.JobBriefInfoDTO;
import org.example.springboot.entity.Job;
import org.example.springboot.entity.Seeker;
import org.example.springboot.entity.SimilarSeeker;

import java.util.List;
import java.util.Set;

public interface JobRecommendationService {
    List<Job> recommendJobs(Integer seekerId, int topN);

    List<SimilarSeeker> findSimilarSeekers(Integer targetSeekerId, List<Seeker> allSeekers, int topK);

    Set<Integer> findRecommendedJobs(Integer targetSeekerId, List<SimilarSeeker> similarSeekers);

    void sortJobsByRecommendationScore(List<Job> jobs, List<SimilarSeeker> similarSeekers);
    PageInfo<JobBriefInfoDTO> pageJobBriefInfoRecommend(Integer seekerId,int topN, Integer pageNum, Integer pageSize);
}
