package org.example.springboot.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum Gender {
    FEMALE("female"), // 数据库存储 "female"
    MALE("male");     // 数据库存储 "male"

    @EnumValue // 标记数据库字段映射
    private final String value;

    Gender(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}