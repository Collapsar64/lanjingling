package org.example.springboot.service.impl;


import org.example.springboot.common.enums.ApplicationStatus;
import org.example.springboot.entity.Application;
import org.example.springboot.mapper.ApplicationMapper;
import org.example.springboot.service.ApplicationService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApplicationServiceImpl implements ApplicationService{
    @Resource
    private ApplicationMapper applicationMapper;

    @Override
    public void add(Application application){applicationMapper.add(application);}

    @Override
    public void deleteById(Integer id){applicationMapper.deleteById(id);}

    @Override
    public List<Application> listBySeekerId(Integer seekerId){return applicationMapper.listBySeekerId(seekerId);}

    @Override
    public List<Application> listByJobId(Integer jobId){return applicationMapper.listByJobId(jobId);}

    @Override
    public void update(Application application){applicationMapper.update(application);}

    @Override
    public void setStatus(Integer applicationId, ApplicationStatus status) {applicationMapper.setStatus(applicationId, status);}

    @Override
    public void setCheckEmployer(Integer applicationId, Boolean flag) {applicationMapper.setCheckEmployer(applicationId, flag);}

    @Override
    public void setCheckSeeker(Integer applicationId, Boolean flag) {applicationMapper.setCheckSeeker(applicationId, flag);}
}
