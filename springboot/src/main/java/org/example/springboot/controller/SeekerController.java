package org.example.springboot.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.example.springboot.common.Result;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.service.SeekerService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/seeker")
public class SeekerController {
    @Resource
    SeekerService seekerService;

    @PostMapping("/login")
    public Result login(String loginId, String password) {
        if (StrUtil.isBlank(loginId) || StrUtil.isBlank(password))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        return Result.success(seekerService.login(loginId, password));
    }
    @PostMapping("/register")
    public Result register(String loginId, String password) {
        if (StrUtil.isBlank(loginId) || StrUtil.isBlank(password)) {
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        }
        seekerService.register(loginId, password);
        return Result.success();
    }

    @PutMapping("/updatePassword")
    public Result updatePassword(String loginId, String password){
        if (StrUtil.isBlank(loginId) || StrUtil.isBlank(password))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        seekerService.updatePassword(loginId, password);
        return Result.success();
    }
}
