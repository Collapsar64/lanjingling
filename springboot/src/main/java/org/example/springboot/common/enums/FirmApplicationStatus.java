package org.example.springboot.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum FirmApplicationStatus {
    SENT("sent"),
    PASSED("passed"),
    REJECTED("rejected");

    @EnumValue // 标记数据库字段映射（移至字段上）
    private final String value;

    FirmApplicationStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
