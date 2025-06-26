package org.example.springboot.entity;

import lombok.Data;

@Data
public class City {
    Integer cityId;
    Integer provinceId;
    String name;
    String provinceName;
}
