package org.example.springboot.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.springboot.entity.enums.Gender;

@Data
@EqualsAndHashCode(callSuper = true)
public class Seeker extends Account{
    private Integer seekerId;
    private Gender gender;
    private String education;
    private Integer workExperience;
    private String CurrentCity;
    private String ExpectedCity;
    private Integer expectedSalaryMin;
    private Integer expectedSalaryMax;
    private String expectedIndustry;
    private String selfIntroduction;
}
