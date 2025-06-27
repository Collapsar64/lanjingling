package org.example.springboot.controller;

import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.example.springboot.common.Result;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.service.EducationService;
import org.example.springboot.service.EmployerService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
