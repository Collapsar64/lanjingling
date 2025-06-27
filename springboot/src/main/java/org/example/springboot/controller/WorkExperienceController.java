package org.example.springboot.controller;

import cn.hutool.core.util.ObjectUtil;
import jakarta.annotation.Resource;
import org.example.springboot.common.Result;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.common.enums.RoleEnum;
import org.example.springboot.entity.Resume;
import org.example.springboot.entity.Seeker;
import org.example.springboot.entity.WorkExperience;
import org.example.springboot.service.ResumeService;
import org.example.springboot.service.WorkExperienceService;
import org.example.springboot.utils.TokenUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("workExperience")
public class WorkExperienceController {
    @Resource
    WorkExperienceService workExperienceService;
    @Resource
    ResumeService resumeService;

    @PostMapping("/add")
    Result add(@RequestBody WorkExperience workExperience){
        workExperienceService.add(workExperience);
        return Result.success();
    }

    @DeleteMapping("/delete")
    Result delete(Integer workExperienceId){
        if(ObjectUtil.isEmpty(workExperienceId))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        RoleEnum role = TokenUtils.getCurrentRole();
        if (role == RoleEnum.EMPLOYER){
            workExperienceService.deleteById(workExperienceId);
        } else {
            return Result.error(ResultCodeEnum.FORBIDDEN);
        }
        return Result.success();
    }


    @GetMapping("/listByResumeId")
    Result listBySeeker(Integer workExperienceId){
        if (workExperienceId == null)
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        Resume resume = resumeService.getById(workExperienceId);
        Seeker seeker = (Seeker) TokenUtils.getCurrentAccount();
        if(!seeker.getSeekerId().equals(resume.getSeekerId()))
            return Result.error(ResultCodeEnum.FORBIDDEN);
        return Result.success(workExperienceService.listByResumeId(workExperienceId));
    }

    @PutMapping("/update")
    Result update(@RequestBody WorkExperience workExperience){
        if (ObjectUtil.isEmpty(workExperience) || ObjectUtil.isEmpty(workExperience.getExperienceId()))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        workExperienceService.update(workExperience);
        return Result.success();
    }
}
