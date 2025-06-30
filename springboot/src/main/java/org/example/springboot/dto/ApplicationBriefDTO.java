package org.example.springboot.dto;

import lombok.Data;
import org.example.springboot.entity.Application;
@Data
public class ApplicationBriefDTO {
    private Application application;
    private JobBriefInfoDTO job;
}
