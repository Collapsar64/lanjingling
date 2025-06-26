package org.example.springboot.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Resume {
    private Integer resumeId;
    private Integer seekerId;
    private String title;
    private String fileUrl;
    private String onlineContent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
