package org.example.springboot.controller;

import cn.hutool.core.util.ObjectUtil;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.apache.ibatis.annotations.Delete;
import org.example.springboot.common.Result;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.common.enums.RoleEnum;
import org.example.springboot.entity.Application;
import org.example.springboot.entity.Employer;
import org.example.springboot.entity.Job;
import org.example.springboot.service.ApplicationService;
import org.example.springboot.service.EmployerService;
import org.example.springboot.utils.TokenUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/Application")
public class ApplicationController {
    @Resource
    private ApplicationService applicationService;

    @PostMapping("/add")
    public Result add(@RequestBody Application application){
        if(ObjectUtil.isEmpty(application) || ObjectUtil.isEmpty(application.getResumeId())
        || ObjectUtil.isEmpty(application.getJobId()) || ObjectUtil.isEmpty(application.getSeekerId())){
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        }
        System.out.println(application);
        applicationService.add(application);
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result delete(Integer applicationId){
        if(ObjectUtil.isEmpty(applicationId))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);

        RoleEnum role = TokenUtils.getCurrentRole();
        if(role == RoleEnum.ADMIN){
            applicationService.deleteById(applicationId);
        } else if (role == RoleEnum.SEEKER){
            applicationService.deleteById(applicationId);
        } else {
            return Result.error(ResultCodeEnum.FORBIDDEN);
        }
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Application application){
        if (ObjectUtil.isEmpty(application) || ObjectUtil.isEmpty(application.getApplicationId()))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        applicationService.update(application);
        return Result.success();
    }

    @GetMapping("/listBySeekerPage")
    public Result listBySeekerPage(Integer seekerId, Integer pageNum, Integer pageSize) {
        if (ObjectUtil.hasEmpty(seekerId, pageNum, pageSize)) {
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        }
        return Result.success(applicationService.listBySeekerIdPage(seekerId, pageNum, pageSize));
    }

    @GetMapping("/listByJobPage")
    public Result listByJobPage(Integer jobId, Integer pageNum, Integer pageSize) {
        if (ObjectUtil.hasEmpty(jobId, pageNum, pageSize)) {
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        }
        return Result.success(applicationService.listByJobIdPage(jobId, pageNum, pageSize));
    }
}
