package org.example.springboot.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
@Data
public class Resume {
    Integer resumeId;
    Integer seekerId;
    String title;
    String fileUrl;
    String onlineContent;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
