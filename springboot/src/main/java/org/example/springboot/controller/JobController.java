package org.example.springboot.controller;

import cn.hutool.core.util.ObjectUtil;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.example.springboot.common.Result;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.common.enums.RoleEnum;
import org.example.springboot.dto.JobBriefInfoDTO;
import org.example.springboot.dto.JobDetailDTO;
import org.example.springboot.entity.Employer;
import org.example.springboot.entity.Firm;
import org.example.springboot.entity.Job;
import org.example.springboot.entity.Seeker;
import org.example.springboot.service.EmployerService;
import org.example.springboot.service.JobService;
import org.example.springboot.utils.TokenUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/job")
public class JobController {
    @Resource
    private JobService jobService;
    @GetMapping("/get")
    public Result getByJobId(Integer jobId){
        if(ObjectUtil.isEmpty(jobId))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        Job job = jobService.getById(jobId);
        if(job == null)
            return Result.error("404", "资源不存在");
        return Result.success(job);
    }
    @GetMapping("/listByEmployerId/{employerId}")
    public Result listByEmployerId(@PathVariable Integer employerId){
         if(ObjectUtil.isEmpty(employerId))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        return Result.success(jobService.listByEmployerId(employerId));
    }
    @GetMapping("listByCondition")
    public Result listByCondition(Job jobCondition, Firm firmCondition){
        return Result.success(jobService.listByCondition(jobCondition, firmCondition));
    }
    @GetMapping("listAll")
    public Result listAll(){
        return Result.success(jobService.listAll());
    }
    @DeleteMapping("/delete")
    public Result delete(Integer jobId){
        if(ObjectUtil.isEmpty(jobId))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);

        RoleEnum role = TokenUtils.getCurrentRole();
        if(role == RoleEnum.ADMIN){
            jobService.deleteById(jobId);
        } else if (role == RoleEnum.EMPLOYER){
            Job job = jobService.getById(jobId);
            Employer employer = (Employer) TokenUtils.getCurrentAccount();
            if(job.getEmployerId().equals(employer.getEmployerId()))
                jobService.deleteById(jobId);
        } else {
            return Result.error(ResultCodeEnum.FORBIDDEN);
        }
        return Result.success();
    }

    @PostMapping("/add")
    public Result add(@RequestBody Job job){
        jobService.add(job);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Job job){
        if (ObjectUtil.isEmpty(job) || ObjectUtil.isEmpty(job.getJobId()))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        jobService.update(job);
        return Result.success();
    }

    @GetMapping("/briefInfo/page")
    public Result allJobBriefInfo(JobBriefInfoDTO jobBriefInfoDTO,
                                  @RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize){
        PageInfo<JobBriefInfoDTO> page = jobService.pageJobBriefInfo(jobBriefInfoDTO, pageNum, pageSize);
        if(!page.hasContent())
            return Result.error("404", "资源不存在");
        return Result.success(page);
    }

    @GetMapping("/detail")
    public Result getDetail(Integer jobId){
        if(jobId == null)
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        JobDetailDTO jobDetailDTO = jobService.getJobDetail(jobId);
        if(jobDetailDTO == null)
            return Result.error("404", "资源不存在");
        return Result.success(jobDetailDTO);
    }
}
