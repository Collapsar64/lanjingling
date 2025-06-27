package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.WorkExperience;

import java.util.List;

@Mapper
public interface WorkExperienceMapper {
    List<WorkExperience> listByResumeId(Integer resumeId);

    int update(WorkExperience workExperience);

    int deleteById(Integer id);

    int add(WorkExperience workExperience);
}
