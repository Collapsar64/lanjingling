package org.example.springboot.entity;

import lombok.Data;

import java.time.LocalDate;
@Data
public class WorkExperience {
    Integer experienceId;
    Integer resumeId;
    String firmName;
    String position;
    LocalDate startDate;
    LocalDate endDate;
    String description;
}
