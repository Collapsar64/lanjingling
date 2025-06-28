package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.Resume;

import java.util.List;

@Mapper
public interface ResumeMapper {
    Resume getById(Integer id);

    List<Resume> listBySeekerId(Integer seekerId);

    int update(Resume resume);

    int deleteById(Integer id);

    int add(Resume resume);

    Resume selectBySeekerId(Integer seekerId);
}