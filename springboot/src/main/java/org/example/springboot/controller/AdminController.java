package org.example.springboot.controller;

import jakarta.annotation.Resource;
import org.example.springboot.common.Result;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.entity.Admin;
import org.example.springboot.service.AdminService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
}
