package org.example.springboot.dto.condition;

import lombok.Data;

@Data
public class ApplicationCondition {
    private Integer applicationId;
    private Integer jobId;
    private Integer seekerId;
    private String position;
    private String status;
    private String employerId;
}
