package org.example.springboot.controller;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.example.springboot.common.Result;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.entity.Account;
import org.example.springboot.entity.Employer;
import org.example.springboot.entity.Seeker;
import org.example.springboot.service.EducationService;
import org.example.springboot.service.EmployerService;
import org.example.springboot.utils.TokenUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/employer")
public class EmployerController {
    @Resource
    private EmployerService employerService;

    @PostMapping("/login")
    public Result login(String loginId, String password) {
        if (StrUtil.isBlank(loginId) || StrUtil.isBlank(password))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        return Result.success(employerService.login(loginId, password));
    }
    @PostMapping("/register")
    public Result register(String loginId, String password) {
        if (StrUtil.isBlank(loginId) || StrUtil.isBlank(password)) {
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        }
        employerService.register(loginId, password);
        return Result.success();
    }

    @PostMapping("/page")
    public Result page(Employer employer, Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageSize == null) {
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        }
        PageInfo<Employer> pageInfo = employerService.pageByCondition(employer, pageNum, pageSize);
        return Result.success(pageInfo);
    }
    @GetMapping("/get")
    public Result get(){
        Account account = TokenUtils.getCurrentAccount();
        if(account instanceof Employer) {
            return Result.success(account);
        } else {
            return Result.error(ResultCodeEnum.FORBIDDEN);
        }
    }

    @PutMapping("/update")
    public Result update(@RequestBody Employer employer){
        if(employer == null || employer.getEmployerId() == null)
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        employer.setLoginId(null);
        employer.setPassword(null);
        employerService.update(employer);
        return Result.success();
    }
}
