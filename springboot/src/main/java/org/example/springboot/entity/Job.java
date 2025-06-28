package org.example.springboot.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class Job {
    private Integer jobId;
    private Integer employerId;
    private String title;
    private String requirement;
    private String description;
    private String province;
    private String city;
    private String workAddress;
    private Integer workExperienceRequired;
    private Integer salaryMin;
    private Integer salaryMax;
    private Integer ageMin;
    private Integer ageMax;
    private Integer probationPeriod;
    private String position;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deadline;
    private Integer viewCount;
    private List<String> tags;
}
