package org.example.springboot.service.impl;

import org.example.springboot.entity.Education;
import org.example.springboot.mapper.EducationMapper;
import org.example.springboot.service.EducationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EducationServiceImpl implements EducationService {

    @Autowired
    private EducationMapper educationMapper;

    @Override
    public List<Education> listByResumeId(Integer resumeId) {
        return educationMapper.listByResumeId(resumeId);
    }

    @Override
    public void update(Education education) {
        educationMapper.update(education);
    }

    @Override
    public void deleteById(Integer id) {
        educationMapper.deleteById(id);
    }

    @Override
    public void add(Education education) {
        educationMapper.add(education);
    }
}
