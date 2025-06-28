package org.example.springboot.controller;

import cn.hutool.core.util.ObjectUtil;
import jakarta.annotation.Resource;
import org.example.springboot.common.Result;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.common.enums.RoleEnum;
import org.example.springboot.entity.*;
import org.example.springboot.service.EducationService;
import org.example.springboot.service.ResumeService;
import org.example.springboot.utils.TokenUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/education")
public class EductionController {
    @Resource
    private EducationService educationService;

    @Resource
    private ResumeService resumeService;

    @PostMapping("/add")
    public Result add(@RequestBody Education education){
        educationService.add(education);
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result delete(Integer educationId){
        if(ObjectUtil.isEmpty(educationId))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        RoleEnum role = TokenUtils.getCurrentRole();
        if (role == RoleEnum.SEEKER){
            educationService.deleteById(educationId);
        } else {
            return Result.error(ResultCodeEnum.FORBIDDEN);
        }
        return Result.success();
    }


    @GetMapping("/listByResumeId")
    public Result listByResumeId(Integer resumeId){
        if (ObjectUtil.isEmpty(resumeId))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        Resume resume = resumeService.getById(resumeId);
        Seeker seeker = (Seeker) TokenUtils.getCurrentAccount();
        if(!seeker.getSeekerId().equals(resume.getSeekerId())){
            System.out.println("???"+seeker.getSeekerId());
            return Result.error(ResultCodeEnum.FORBIDDEN);}
        List<Education> list = educationService.listByResumeId(resumeId);
        if(list == null || list.isEmpty())
            return Result.error("404", "资源不存在");
        return Result.success(list);
    }

    @PutMapping("/update")
    public Result update(@RequestBody Education education){
        if (ObjectUtil.isEmpty(education) || ObjectUtil.isEmpty(education.getEducationId()))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        educationService.update(education);
        return Result.success();
    }

}
