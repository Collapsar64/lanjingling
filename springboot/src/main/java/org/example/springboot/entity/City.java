package org.example.springboot.entity;

import lombok.Data;

@Data
public class City {
    private Integer cityId;
    private Integer provinceId;
    private String name;
    private String provinceName;
}
