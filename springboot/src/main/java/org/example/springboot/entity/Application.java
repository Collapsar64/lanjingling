package org.example.springboot.entity;

import lombok.Data;
import org.example.springboot.common.enums.ApplicationStatus;

import java.time.LocalDateTime;
@Data
public class Application {
    Integer applicationId;
    Integer jobId;
    Integer seekerId;
    Integer resumeId;
    ApplicationStatus status;
    String employerNotes;
    Boolean checkEmployer;
    Boolean checkSeeker;
    LocalDateTime createAt;
    LocalDateTime updateAt;
}
