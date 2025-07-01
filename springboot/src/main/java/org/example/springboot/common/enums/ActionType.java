package org.example.springboot.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum ActionType {
    CLICK("click"),
    APPLY("apply");
    @EnumValue // 标记数据库字段映射（移至字段上）
    private final String value;

    ActionType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }


    }
