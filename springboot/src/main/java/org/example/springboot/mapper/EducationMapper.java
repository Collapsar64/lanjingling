package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.Education;

import java.util.List;

@Mapper
public interface EducationMapper {
    List<Education> listBySeekerId(Integer seekerId);

    int update(Education education);

    int deleteById(Integer id);

    int add(Education education);
}
