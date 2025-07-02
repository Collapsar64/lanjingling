package org.example.springboot.controller;

import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.example.springboot.common.Result;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.entity.Account;
import org.example.springboot.entity.Admin;
import org.example.springboot.entity.Seeker;
import org.example.springboot.service.AdminService;
import org.example.springboot.utils.TokenUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Resource
    private AdminService adminService;

    @GetMapping("/getByAccountId")
    public Result getByAccountId(@RequestParam Integer accountId) {
        Admin admin = adminService.getByAccountId(accountId);
        if (admin != null) {
            return Result.success(admin);
        } else {
            return Result.error(ResultCodeEnum.valueOf("未找到对应的管理员"));
        }
    }
    @GetMapping("/getByAdminId")
    public Result getByAdminId(@RequestParam Integer adminId) {
        Admin admin = adminService.getByAdminId(adminId);
        if (admin != null) {
            return Result.success(admin);
        } else {
            return Result.error(ResultCodeEnum.valueOf("未找到对应的管理员"));
        }
    }
    @GetMapping("/getByLoginId")
    public Result getByLoginId(@RequestParam String loginId) {
        Admin admin = adminService.getByLoginId(loginId);
        if (admin != null) {
            return Result.success(admin);
        } else {
            return Result.error(ResultCodeEnum.valueOf("未找到对应的管理员"));
        }
    }
    @PostMapping("/login")
    public Result login(String loginId, String password) {
        if (StrUtil.isBlank(loginId) || StrUtil.isBlank(password))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        return Result.success(adminService.login( loginId, password));
    }

    @GetMapping("/get")
    public Result get(){
        Account account = TokenUtils.getCurrentAccount();
        if(account instanceof Admin) {
            return Result.success(account);
        } else {
            return Result.error(ResultCodeEnum.FORBIDDEN);
        }
    }

}
