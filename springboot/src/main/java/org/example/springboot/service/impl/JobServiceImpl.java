package org.example.springboot.service.impl;

import org.example.springboot.entity.Firm;
import org.example.springboot.entity.Job;
import org.example.springboot.mapper.JobMapper;
import org.example.springboot.service.JobService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class JobServiceImpl implements JobService {

    @Resource
    private JobMapper jobMapper;

    @Override
    public void add(Job job){jobMapper.add(job);}

    @Override
    public void deleteById(Integer id){jobMapper.deleteById(id);}

    @Override
    public List<Job> listAll(){return jobMapper.listAll();}

    @Override
    public List<Job> listByEmployerId(Integer employerId){return jobMapper.listByEmployerId(employerId);}

    @Override
    public List<Job> listByCondition(Job jobCondition, Firm firmCondition){return jobMapper.listByCondition(jobCondition,firmCondition);}

    @Override
    public Job getById(Integer id){return jobMapper.getById(id);}

    @Override
    public void update(Job job){jobMapper.update(job);}

    @Override
    public void addViewCount(Integer jobId) {jobMapper.addViewCount(jobId);}

}
