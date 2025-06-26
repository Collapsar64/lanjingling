package org.example.springboot.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.springboot.entity.enums.Gender;

@Data
@EqualsAndHashCode(callSuper = true)
public class Employer extends Account{
    private Integer employerId;
    private Integer firmId;
    private Gender gender;
    private String firmName;
    private String position;
}
