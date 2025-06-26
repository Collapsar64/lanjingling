package org.example.springboot.entity;

import lombok.Data;

@Data
public class Firm {
    private Integer firmId;
    private String firmName;
    private String logoUrl;
    private String type;
    private String address;
    private String phone;
    private String industry;
    private String introduction;
}
