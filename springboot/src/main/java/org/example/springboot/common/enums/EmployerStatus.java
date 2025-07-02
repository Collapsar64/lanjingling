package org.example.springboot.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum EmployerStatus {
    UNTREATED("untreated"),
    TREATED("treated"),
    REJECTED("rejected");

    @EnumValue // 标记数据库字段映射
    private final String value;

    EmployerStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
