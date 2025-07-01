package org.example.springboot.service.impl;

import org.example.springboot.common.enums.ActionType;
import org.example.springboot.entity.Seeker;
import org.example.springboot.entity.SeekerAction;
import org.example.springboot.mapper.SeekerActionMapper;
import org.example.springboot.service.SeekerService;
import org.example.springboot.service.SeekerSimilarityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service

public class SeekerSimilarityServiceImpl implements SeekerSimilarityService {
    @Autowired
    private SeekerActionMapper seekerActionMapper;
    @Autowired
    private SeekerService seekerService;

    @Override
    public double calculateSimilarity(Integer seekerId1, Integer seekerId2) {
        Seeker seeker1 = seekerService.getBySeekerId(seekerId1);
        Seeker seeker2 = seekerService.getBySeekerId(seekerId2);

        List<SeekerAction> actions1 = seekerActionMapper.selectBySeekerId(seekerId1);
        List<SeekerAction> actions2 = seekerActionMapper.selectBySeekerId(seekerId2);

        Map<String, Double> vector1 = buildSeekerVector(seeker1, actions1);
        Map<String, Double> vector2 = buildSeekerVector(seeker2, actions2);

        // 计算余弦相似度
        return cosineSimilarity(vector1, vector2);
    }

    @Override
    public Map<String, Double> buildSeekerVector(Seeker seeker, List<SeekerAction> actions) {

        Map<String, Double> vector = new HashMap<>();

        // 1. 地区特征 (one-hot编码)
        vector.put("region_" + seeker.getExpectedCity(), 1.0);

        // 2. 行业特征 (根据偏好和行为加权)
        vector.put("industry_" + seeker.getExpectedIndustry(), 1.0);

        // 3. 年龄特征 (归一化到0-1)
        double normalizedAge = normalizeAge((seeker.getAge() != null ? seeker.getAge() : 39));
        vector.put("age", normalizedAge);

        // 4. 行为特征 (点击和投递)
        Map<Integer, Double> jobScores = new HashMap<>();
        for (SeekerAction action : actions) {
            double score = jobScores.getOrDefault(action.getJobId(), 0.0);
            score += action.getActionType().equals(ActionType.CLICK) ? 1.0 : 5.0; // 投递权重更高
            jobScores.put(action.getJobId(), score);
        }

        // 将行为特征加入向量
        for (Map.Entry<Integer, Double> entry : jobScores.entrySet()) {
            vector.put("job_" + entry.getKey(), entry.getValue());
        }

        return vector;
    }

    @Override
    public double normalizeAge(int age) {
        return Math.min(1.0, Math.max(0.0, (age - 18) / 42.0));
    }

    @Override
    public double cosineSimilarity(Map<String, Double> vectorA, Map<String, Double> vectorB) {
        // 获取所有唯一的特征键
        Set<String> allKeys = new HashSet<>();
        allKeys.addAll(vectorA.keySet());
        allKeys.addAll(vectorB.keySet());

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (String key : allKeys) {
            double a = vectorA.getOrDefault(key, 0.0);
            double b = vectorB.getOrDefault(key, 0.0);

            dotProduct += a * b;
            normA += Math.pow(a, 2);
            normB += Math.pow(b, 2);
        }

        if (normA == 0 || normB == 0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
