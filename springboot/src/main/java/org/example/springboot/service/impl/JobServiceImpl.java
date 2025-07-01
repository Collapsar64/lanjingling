package org.example.springboot.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.example.springboot.common.enums.ActionType;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.dto.JobBriefInfoDTO;
import org.example.springboot.dto.JobDetailDTO;
import org.example.springboot.entity.*;
import org.example.springboot.exception.CustomException;
import org.example.springboot.mapper.JobMapper;
import org.example.springboot.service.EmployerService;
import org.example.springboot.service.FirmService;
import org.example.springboot.service.JobService;
import jakarta.annotation.Resource;
import org.example.springboot.service.SeekerActionService;
import org.example.springboot.utils.TokenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Service
public class JobServiceImpl implements JobService {

    @Resource
    private JobMapper jobMapper;

    @Resource
    private EmployerService employerService;

    @Resource
    private FirmService firmService;

    @Autowired
    private SeekerActionService seekerActionService;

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

    @Transactional
    @Override
    public void addViewCount(Integer jobId) {
        Account account =  TokenUtils.getCurrentAccount();
        if(account instanceof Admin || account instanceof Employer)
            return;
        jobMapper.addViewCount(jobId);
        SeekerAction seekerAction = new SeekerAction();
        seekerAction.setJobId(jobId);
        seekerAction.setSeekerId(((Seeker) account).getSeekerId());
        seekerAction.setActionType(ActionType.CLICK);
        seekerActionService.add(seekerAction);
    }

    @Override
    public List<JobBriefInfoDTO> listJobBriefInfo(JobBriefInfoDTO jobBriefInfoDTO) {
        return jobMapper.selectJobBriefInfo(jobBriefInfoDTO);
    }

    @Override
    public PageInfo<JobBriefInfoDTO> pageJobBriefInfo(JobBriefInfoDTO jobBriefInfoDTO, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<JobBriefInfoDTO> list = this.listJobBriefInfo(jobBriefInfoDTO);
        return PageInfo.of(list);

    }

    @Override
    public JobDetailDTO getJobDetail(Integer jobId) {
        Job job = this.getById(jobId);
        Employer employer = employerService.getByEmployerId(job.getEmployerId());
        Firm firm = firmService.getByFirmId(employer.getFirmId());

        JobDetailDTO jobDetailDTO = new JobDetailDTO();
        jobDetailDTO.setJob(job);
        jobDetailDTO.setEmployer(employer);
        jobDetailDTO.setFirm(firm);

        return jobDetailDTO;
    }



}
