package org.example.springboot.entity.vo;

import lombok.Data;
import org.example.springboot.entity.Education;
import org.example.springboot.entity.Resume;
import org.example.springboot.entity.WorkExperience;

import java.time.LocalDateTime;
import java.util.List;
@Data
public class ResumeVO {
    Resume resume;
    List<Education> educationList;
    List<WorkExperience> workExperienceList;
}
