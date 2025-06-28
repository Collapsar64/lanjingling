package org.example.springboot.entity;

import lombok.Data;
import org.example.springboot.common.enums.ApplicationStatus;

import java.time.LocalDateTime;

@Data
public class Application {
    private Integer applicationId;
    private Integer jobId;
    private Integer seekerId;
    private Integer resumeId;
    private ApplicationStatus status;
    private String employerNotes;
    private Boolean checkEmployer;
    private Boolean checkSeeker;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
