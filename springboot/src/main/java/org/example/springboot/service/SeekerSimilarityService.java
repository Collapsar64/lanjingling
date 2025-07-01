package org.example.springboot.service;

import org.example.springboot.entity.Seeker;
import org.example.springboot.entity.SeekerAction;

import java.util.List;
import java.util.Map;

public interface SeekerSimilarityService {
    double calculateSimilarity(Integer seekerId1, Integer seekerId2);

    Map<String, Double> buildSeekerVector(Seeker seeker, List<SeekerAction> actions);

    double normalizeAge(int age);

    double cosineSimilarity(Map<String, Double> vectorA, Map<String, Double> vectorB);
}
