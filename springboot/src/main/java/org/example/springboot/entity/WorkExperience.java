package org.example.springboot.entity;

import lombok.Data;

import java.time.LocalDate;

@Data
public class WorkExperience {
    private Integer experienceId;
    private Integer resumeId;
    private String firmName;
    private String position;
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;
}
