package org.example.springboot.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.springboot.entity.Application;

@EqualsAndHashCode(callSuper = true)
@Data
public class ApplicationDTO extends Application {
    private String realName;
    private String gender;
    private String education;
    private String workExperience;
    private String age;
    private String title;
    private String position;
    private Integer employerId;
}
