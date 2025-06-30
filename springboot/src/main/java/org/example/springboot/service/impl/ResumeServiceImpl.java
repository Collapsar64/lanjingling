package org.example.springboot.service.impl;

import jakarta.annotation.Resource;
import org.example.springboot.dto.ResumeDTO;
import org.example.springboot.entity.Education;
import org.example.springboot.entity.Resume;
import org.example.springboot.entity.Seeker;
import org.example.springboot.entity.WorkExperience;
import org.example.springboot.exception.CustomException;
import org.example.springboot.mapper.ResumeMapper;
import org.example.springboot.mapper.SeekerMapper;
import org.example.springboot.service.EducationService;
import org.example.springboot.service.ResumeService;
import org.example.springboot.service.SeekerService;
import org.example.springboot.service.WorkExperienceService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
@Service
public class ResumeServiceImpl implements ResumeService {
    @Resource
    private ResumeMapper resumeMapper;
    @Resource
    private SeekerMapper seekerMapper;
    @Resource
    private EducationService educationService;
    @Resource
    private WorkExperienceService workExperienceService;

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

    @Override
    public ResumeDTO getDetail(Integer seekerId) {
        Seeker seeker = seekerMapper.selectBySeekerId(seekerId);
        if(seeker == null)
            seeker = new Seeker();
        ResumeDTO resumeDTO = new ResumeDTO(seeker);
        Resume resume = this.getBySeekerId(seekerId);
        if (resume == null)
            resume = new Resume();
        resumeDTO.setResume(resume);
        resumeDTO.setEducationList(educationService.listByResumeId(resume.getResumeId()));
        resumeDTO.setWorkExperienceList(workExperienceService.listByResumeId(resume.getResumeId()));
        return resumeDTO;
    }

    @Override
    public Resume getBySeekerId(Integer seekerId) {
        return resumeMapper.selectBySeekerId(seekerId);
    }
}