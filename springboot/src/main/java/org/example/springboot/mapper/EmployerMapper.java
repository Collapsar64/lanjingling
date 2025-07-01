package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.Employer;
import org.example.springboot.entity.Seeker;

import java.util.List;

@Mapper
public interface EmployerMapper {

    Employer selectByLoginId(String loginId);
    Employer selectByEmployerId(Integer employerId);

    void insert(Employer employer);

    List<Employer> selectAll();

    List<Employer> selectByCondition(Employer employer);

    void update(Employer employer);
}
