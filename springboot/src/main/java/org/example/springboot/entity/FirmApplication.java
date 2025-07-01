package org.example.springboot.entity;

import lombok.Data;
import org.example.springboot.common.enums.FirmApplicationStatus;

@Data
public class FirmApplication {
    private Integer id;
    private Integer firmName;
    private String industry;
    private String businessLicense;
    private String frontIdCard;
    private String backIdCard;
    private FirmApplicationStatus status;
    private Integer employerId;
    private String code;
}
