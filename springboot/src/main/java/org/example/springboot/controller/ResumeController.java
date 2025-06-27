package org.example.springboot.controller;

import cn.hutool.core.util.ObjectUtil;
import jakarta.annotation.Resource;
import org.example.springboot.common.Result;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.common.enums.RoleEnum;
import org.example.springboot.dto.ResumeDTO;
import org.example.springboot.entity.Employer;
import org.example.springboot.entity.Job;
import org.example.springboot.entity.Resume;
import org.example.springboot.entity.Seeker;
import org.example.springboot.service.ResumeService;
import org.example.springboot.utils.TokenUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("resume")
public class ResumeController {
    @Resource
    private ResumeService resumeService;

    @PostMapping("/add")
    public Result add(@RequestBody Resume resume){
        resumeService.add(resume);
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result delete(Integer resumeId){
        if(ObjectUtil.isEmpty(resumeId))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);

        RoleEnum role = TokenUtils.getCurrentRole();
        if(role == RoleEnum.ADMIN){
            resumeService.deleteById(resumeId);
        } else if (role == RoleEnum.SEEKER){
            Resume resume = resumeService.getById(resumeId);
            Seeker seeker = (Seeker) TokenUtils.getCurrentAccount();
            if(resume.getSeekerId().equals(seeker.getSeekerId()))
                resumeService.deleteById(resumeId);
        } else {
            return Result.error(ResultCodeEnum.FORBIDDEN);
        }
        return Result.success();
    }

    @GetMapping("/get")
    public Result getByResumeId(Integer resumeId){
        if(ObjectUtil.isEmpty(resumeId))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        return Result.success(resumeService.getById(resumeId));
    }

    @GetMapping("listBySeekerId")
    public Result listBySeekerId(Integer seekerId){
        if(ObjectUtil.isEmpty(seekerId))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        return Result.success(resumeService.listBySeekerId(seekerId));
    }

    @PutMapping("/update")
    public Result update(@RequestBody Resume resume){
        if (ObjectUtil.isEmpty(resume) || ObjectUtil.isEmpty(resume.getResumeId()))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        resumeService.update(resume);
        return Result.success();
    }

    @GetMapping("/detail")
    public Result getDetail(Integer seekerId) {
        if(seekerId == null)
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        ResumeDTO resumeDTO = resumeService.getDetail(seekerId);
        return Result.success(resumeDTO);
    }
}
