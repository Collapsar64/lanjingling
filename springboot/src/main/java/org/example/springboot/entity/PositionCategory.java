package org.example.springboot.entity;

import lombok.Data;

@Data
public class PositionCategory {
    Integer positionId;
    Integer industryId;
    String name;
    String industryName;
}
