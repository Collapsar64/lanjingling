package org.example.springboot.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum ApplicationStatus {
    NOTVIEWED("notviewed"),
    VIEWED("viewed"),
    INTERESTING("interesting"),
    REJECTED("rejected"),
    HIRED("hired"),
    CANCEL("cancel");

    @EnumValue // 标记数据库字段映射（移至字段上）
    private final String value;

    ApplicationStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}