package org.example.springboot.controller;

import cn.hutool.core.util.ObjectUtil;
import jakarta.annotation.Resource;
import org.example.springboot.common.Result;
import org.example.springboot.common.enums.ApplicationStatus;
import org.example.springboot.common.enums.EmployerStatus;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.common.enums.RoleEnum;
import org.example.springboot.dto.ApplicationBriefDTO;
import org.example.springboot.dto.ApplicationDTO;
import org.example.springboot.dto.condition.ApplicationCondition;
import org.example.springboot.entity.Application;
import org.example.springboot.service.ApplicationService;
import org.example.springboot.utils.TokenUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/application")
public class ApplicationController {
    @Resource
    private ApplicationService applicationService;

    @PostMapping("/add")
    public Result add(@RequestBody Application application){
        if(ObjectUtil.isEmpty(application)
        || ObjectUtil.isEmpty(application.getJobId()) || ObjectUtil.isEmpty(application.getSeekerId())){
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        }
        applicationService.addWithRecordAction(application);
        return Result.success(application.getApplicationId());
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

    @PutMapping("/cancel/{applicationId}")
    public Result cancel(@PathVariable Integer applicationId){
        if(ObjectUtil.isEmpty(applicationId))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        RoleEnum role = TokenUtils.getCurrentRole();
        if(role == RoleEnum.ADMIN){
            applicationService.cancelById(applicationId);
        } else if (role == RoleEnum.SEEKER){
            applicationService.cancelById(applicationId);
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

    @GetMapping("/myApplications/{seekerId}")
    public Result myApplications(@PathVariable Integer seekerId) {
        // 根据seekerId查询申请记录
        List<ApplicationBriefDTO> applicationBriefDTOList = applicationService.listBriefBySeekerId(seekerId);
        // 返回结果
        return Result.success(applicationBriefDTOList);
    }

    @GetMapping("/condition")
    public Result listByCondition(ApplicationDTO condition){
        List<ApplicationDTO> list = applicationService.listByCondition(condition);
        if (list == null || list.isEmpty())
            return Result.error("404","资源不存在");
        return Result.success(list);
    }

    @PostMapping("/setStatus")
    public Result setStatus(Integer applicationId, ApplicationStatus status){
        if(applicationId == null || status == null)
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        applicationService.setStatus(applicationId, status);
        return Result.success();
    }
}
