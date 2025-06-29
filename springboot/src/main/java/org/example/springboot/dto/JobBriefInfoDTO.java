package org.example.springboot.dto;

import lombok.Data;
import org.example.springboot.common.enums.Gender;

import java.time.LocalDateTime;
import java.util.List;
@Data
public class JobBriefInfoDTO {
    // job
    private Integer jobId;
    private String title;
    private String description;
    private String province;
    private String city;
    private Integer workExperienceRequired;
    private Integer salaryMin;
    private Integer salaryMax;
    private Integer ageMin;
    private Integer ageMax;
    private Integer probationPeriod;
    private LocalDateTime deadline;
    private List<String> tags;

    // firm
    private String firmName;
    private String logoUrl;
    private String type;
    private String industry;

    // account
    private String realName;
    private String avatarUrl;

    // employer
    private Gender gender;
    private String position;
}
