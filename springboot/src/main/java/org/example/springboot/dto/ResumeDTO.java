package org.example.springboot.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.example.springboot.common.enums.Gender;
import org.example.springboot.entity.Education;
import org.example.springboot.entity.Resume;
import org.example.springboot.entity.Seeker;
import org.example.springboot.entity.WorkExperience;

import java.util.List;
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class ResumeDTO extends Resume {
    private String realName;
    private String avatarUrl;
    private String phone;
    private String email;
    private Gender gender;
    private String education;
    private Integer workExperience;
    private String CurrentCity;
    private String ExpectedCity;
    private Integer expectedSalaryMin;
    private Integer expectedSalaryMax;
    private String expectedIndustry;
    private String selfIntroduction;
    private List<Education> educationList;
    private List<WorkExperience> workExperienceList;
    private Integer age;

    public ResumeDTO(Seeker seeker){
        this.realName = seeker.getRealName();
        this.avatarUrl = seeker.getAvatarUrl();
        this.phone = seeker.getPhone();
        this.email = seeker.getEmail();
        this.gender = seeker.getGender();
        this.education = seeker.getEducation();
        this.age = seeker.getAge();
        this.workExperience = seeker.getWorkExperience();
        this.CurrentCity = seeker.getCurrentCity();
        this.ExpectedCity = seeker.getExpectedCity();
        this.expectedSalaryMin = seeker.getExpectedSalaryMin();
        this.expectedSalaryMax = seeker.getExpectedSalaryMax();
        this.expectedIndustry = seeker.getExpectedIndustry();
        this.selfIntroduction = seeker.getSelfIntroduction();
    }

    public void setResume(Resume resume){
        super.setResumeId(resume.getResumeId());
        super.setSeekerId(resume.getSeekerId());
        super.setTitle(resume.getTitle());
        super.setFileUrl(resume.getFileUrl());
        super.setOnlineContent(resume.getOnlineContent());
        super.setCreatedAt(resume.getCreatedAt());
        super.setUpdatedAt(resume.getUpdatedAt());
    }
}
