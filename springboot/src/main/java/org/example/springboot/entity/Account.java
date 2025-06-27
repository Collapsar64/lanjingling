package org.example.springboot.entity;

import lombok.Data;
import org.example.springboot.common.enums.RoleEnum;

import java.time.LocalDateTime;

@Data
public class Account {
    private Integer accountId;
    private String realName;
    private String avatarUrl;
    private String password;
    private RoleEnum role;
    private String phone;
    private String email;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
