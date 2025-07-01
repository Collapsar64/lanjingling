package org.example.springboot.entity;

import lombok.Data;

@Data
public class SimilarSeeker {
    private final Integer seekerId;
    private final double similarity;
}
