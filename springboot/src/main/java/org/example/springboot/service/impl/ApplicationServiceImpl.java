package org.example.springboot.service.impl;


import cn.hutool.core.util.EnumUtil;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import org.example.springboot.common.enums.ActionType;
import org.example.springboot.common.enums.ApplicationStatus;
import org.example.springboot.dto.ApplicationBriefDTO;
import org.example.springboot.dto.ApplicationDTO;
import org.example.springboot.dto.JobBriefInfoDTO;
import org.example.springboot.dto.condition.ApplicationCondition;
import org.example.springboot.entity.*;
import org.example.springboot.mapper.ApplicationMapper;
import org.example.springboot.service.ApplicationService;
import jakarta.annotation.Resource;
import org.example.springboot.service.JobService;
import org.example.springboot.service.SeekerActionService;
import org.example.springboot.utils.TokenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ApplicationServiceImpl implements ApplicationService{
    @Resource
    private ApplicationMapper applicationMapper;

    @Resource
    private JobService jobService;

    @Autowired
    private SeekerActionService seekerActionService;

    @Override
    @Transactional
    public void addWithRecordAction(Application application){
        Account account =  TokenUtils.getCurrentAccount();
        if(account instanceof Admin || account instanceof Employer)
            return;
        this.add(application);
        SeekerAction seekerAction = new SeekerAction();
        seekerAction.setJobId(application.getJobId());
        seekerAction.setSeekerId(((Seeker) account).getSeekerId());
        seekerAction.setActionType(ActionType.APPLY);
        seekerActionService.add(seekerAction);
    }

    @Override
    public void add(Application application){
         applicationMapper.add(application);
    }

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

    @Override
    public List<Application> listBySeekerIdPage(Integer seekerId, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        return applicationMapper.listBySeekerIdPage(seekerId, offset, pageSize);
    }

    @Override
    public List<Application> listByJobIdPage(Integer jobId, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        return applicationMapper.listByJobIdPage(jobId, offset, pageSize);
    }

    @Override
    public List<ApplicationBriefDTO> listBriefBySeekerId(Integer seekerId) {
        // 参数校验
        if (seekerId == null || seekerId <= 0) {
            return Collections.emptyList();
        }

        // 获取求职者的所有申请
        List<Application> applications = this.listBySeekerId(seekerId);
        if (applications == null || applications.isEmpty()) {
            return Collections.emptyList();
        }

        // 获取所有职位简要信息（使用原有服务）
        JobBriefInfoDTO condition = new JobBriefInfoDTO(); // 使用空条件查询所有
        List<JobBriefInfoDTO> allJobBriefInfos = jobService.listJobBriefInfo(condition);
        if (allJobBriefInfos == null || allJobBriefInfos.isEmpty()) {
            return Collections.emptyList();
        }

        // 将职位信息转换为Map提高查询效率
        Map<Integer, JobBriefInfoDTO> jobInfoMap = allJobBriefInfos.stream()
                .collect(Collectors.toMap(JobBriefInfoDTO::getJobId, Function.identity()));

        // 构建结果列表
        List<ApplicationBriefDTO> result = new ArrayList<>();
        for (Application application : applications) {
            JobBriefInfoDTO jobInfo = jobInfoMap.get(application.getJobId());
            if (jobInfo != null) {
                ApplicationBriefDTO dto = new ApplicationBriefDTO();
                dto.setApplication(application);
                dto.setJob(jobInfo);
                result.add(dto);
            }
        }

        return result;
    }

    @Override
    public void cancelById(Integer applicationId) {
        Application application = new Application();
        application.setApplicationId(applicationId);
        application.setStatus(ApplicationStatus.CANCEL);
        this.update(application);
    }

    @Override
    public List<ApplicationDTO> listByCondition(ApplicationDTO condition) {
        List<ApplicationDTO> list = applicationMapper.selectInApplicationAndSeekerAndJob(condition);
        return list;
    }

}
