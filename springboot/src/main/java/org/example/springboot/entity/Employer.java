package org.example.springboot.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.springboot.common.enums.EmployerStatus;
import org.example.springboot.common.enums.Gender;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class Employer extends Account{
    private Integer employerId;
    private String loginId;
    private Integer firmId;
    private String gender;
    private String firmName;
    private String position;
    private Integer level;
    private EmployerStatus status;
    private LocalDateTime dealTime;
    private Integer OpId;
}
