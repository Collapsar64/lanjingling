package org.example.springboot.entity;

import lombok.Data;
import org.example.springboot.common.enums.RoleEnum;

import java.time.LocalDateTime;

@Data
public class Account {
    Integer accountId;
    String realName;
    String avatarUrl;
    String password;
    RoleEnum role;
    String phone;
    String email;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
