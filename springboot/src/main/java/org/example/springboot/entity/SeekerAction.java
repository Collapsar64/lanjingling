package org.example.springboot.entity;

import lombok.Data;
import org.example.springboot.common.enums.ActionType;

import java.time.LocalDate;
import java.time.LocalDateTime;
@Data
public class SeekerAction {
    private Integer id;
    private Integer seekerId;
    private Integer jobId;
    private ActionType actionType;
    private LocalDateTime actionTime;
}
