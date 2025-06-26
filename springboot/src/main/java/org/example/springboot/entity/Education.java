package org.example.springboot.entity;

import lombok.Data;

import java.time.LocalDate;
import java.util.Date;

@Data
public class Education {
    private Integer educationId;
    private Integer resumeId;
    private String schoolName;
    private String major;
    private String degree;
    private LocalDate startDate;
    private LocalDate endDate;
}
