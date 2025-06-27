package org.example.springboot.service.impl;

import jakarta.annotation.Resource;
import org.example.springboot.entity.Resume;
import org.example.springboot.mapper.ResumeMapper;
import org.example.springboot.service.ResumeService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
@Service
public class ResumeServiceImpl implements ResumeService {
    @Resource
    private ResumeMapper resumeMapper;

    @Override
    public Resume getById(Integer id) {
        return resumeMapper.getById(id);
    }

    @Override
    public List<Resume> listBySeekerId(Integer seekerId) {
        return resumeMapper.listBySeekerId(seekerId);
    }

    @Override
    public void update(Resume resume) {
        resumeMapper.update(resume);
    }

    @Override
    public void deleteById(Integer id) {
        resumeMapper.deleteById(id);
    }

    @Override
    public void add(Resume resume) {
        resumeMapper.add(resume);
    }
}