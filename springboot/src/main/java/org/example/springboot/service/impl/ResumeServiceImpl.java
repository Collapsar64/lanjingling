package org.example.springboot.service.impl;

import jakarta.annotation.Resource;
import org.example.springboot.entity.Resume;
import org.example.springboot.mapper.ResumeMapper;
import org.example.springboot.service.ResumeService;

import java.time.LocalDateTime;
import java.util.List;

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
        resume.setUpdatedAt(LocalDateTime.now()); // 自动设置更新时间
        resumeMapper.update(resume);
    }

    @Override
    public void deleteById(Integer id) {
        resumeMapper.deleteById(id);
    }

    @Override
    public void add(Resume resume) {
        LocalDateTime now = LocalDateTime.now();
        resume.setCreatedAt(now);    // 自动设置创建时间
        resume.setUpdatedAt(now);    // 同时设置更新时间
        resumeMapper.add(resume);
    }
}