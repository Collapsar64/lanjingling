package org.example.springboot.entity;

import lombok.Data;

@Data
public class PositionCategory {
    private Integer positionId;
    private Integer industryId;
    private String name;
    private String industryName;
}
