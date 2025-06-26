package org.example.springboot.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Account {
    private Integer accountId;
    private String realName;
    private String AvatarUrl;
    private String password;
    private String phone;
    private  String email;
    private LocalDateTime createdAt;
    private LocalDateTime UpdatedAt;
}
