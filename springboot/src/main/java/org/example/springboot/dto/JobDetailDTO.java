package org.example.springboot.dto;

import lombok.Data;
import org.example.springboot.entity.Employer;
import org.example.springboot.entity.Firm;
import org.example.springboot.entity.Job;

@Data
public class JobDetailDTO {
    private Job job;
    private Employer employer;
    private Firm firm;
}
