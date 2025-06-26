package org.example.springboot.entity;

import lombok.Data;

@Data
public class Firm {
    Integer firmId;
    String firmName;
    String logoUrl;
    String type;
    String address;
    String phone;
    String industry;
    String introduction;
}
