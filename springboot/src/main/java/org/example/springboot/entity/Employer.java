package org.example.springboot.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.springboot.entity.enums.Gender;

@Data
@EqualsAndHashCode(callSuper = true)
public class Employer extends Account{
    Integer employerId;
    Integer firmId;
    Gender gender;
    String firmName;
    String position;
}
