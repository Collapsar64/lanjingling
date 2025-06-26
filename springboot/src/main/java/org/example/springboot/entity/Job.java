package org.example.springboot.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class Job {
    Integer jobId;
    Integer employerId;
    String title;
    String requirement;
    String description;
    String province;
    String city;
    String workAddress;
    Integer workExperienceRequirement;
    Integer salaryMin;
    Integer salaryMax;
    Integer ageMin;
    Integer ageMax;
    Integer probationPeriod;
    String position;
    LocalDateTime createdAt;
    LocalDateTime updateAt;
    LocalDateTime deadline;
    Integer viewCount;
    List<String> tags;
}
