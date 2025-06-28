package org.example.springboot.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum RoleEnum {
    // 管理员
    ADMIN("admin"),
    SEEKER("seeker"),
    EMPLOYER("employer");

    @EnumValue // 标记数据库字段映射
    private final String value;

    RoleEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}