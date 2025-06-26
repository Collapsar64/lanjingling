package org.example.springboot.entity;

import lombok.Data;

import java.time.LocalDate;
import java.util.Date;

@Data
public class Education {
    Integer educationId;
    Integer resumeId;
    String schoolName;
    String major;
    String degree;
    LocalDate startDate;
    LocalDate endDate;
}
