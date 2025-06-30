package org.example.springboot.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.springboot.common.enums.Gender;
@Data
@EqualsAndHashCode(callSuper = true)
public class Seeker extends Account{
    Integer seekerId;
    String loginId;
    Gender gender;
    Integer age;
    String education;
    Integer workExperience;
    String CurrentCity;
    String ExpectedCity;
    Integer expectedSalaryMin;
    Integer expectedSalaryMax;
    String expectedIndustry;
    String selfIntroduction;
}
