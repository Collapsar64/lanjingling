package org.example.springboot.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Account {
    Integer accountId;
    String realName;
    String AvatarUrl;
    String password;
    String phone;
    String email;
    LocalDateTime createdAt;
    LocalDateTime UpdatedAt;
}
