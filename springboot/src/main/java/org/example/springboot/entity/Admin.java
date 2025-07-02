package org.example.springboot.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Admin extends Account{
    private Integer accountId;
    private String adminId;
    private String loginId;
    private String password;

}
