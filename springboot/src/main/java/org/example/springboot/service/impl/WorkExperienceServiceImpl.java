package org.example.springboot.service.impl;

import org.example.springboot.entity.WorkExperience;
import org.example.springboot.mapper.WorkExperienceMapper;
import org.example.springboot.service.WorkExperienceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkExperienceServiceImpl implements WorkExperienceService {

    @Autowired
    private WorkExperienceMapper workExperienceMapper;

    @Override
    public List<WorkExperience> listBySeekerId(Integer seekerId) {
        return workExperienceMapper.listBySeekerId(seekerId);
    }

    @Override
    public void update(WorkExperience workExperience) {
        workExperienceMapper.update(workExperience);
    }

    @Override
    public void deleteById(Integer id) {
        workExperienceMapper.deleteById(id);
    }

    @Override
    public void add(WorkExperience workExperience) {
        workExperienceMapper.add(workExperience);
    }
}
