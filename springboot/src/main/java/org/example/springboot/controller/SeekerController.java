package org.example.springboot.controller;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.example.springboot.common.Result;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.entity.Account;
import org.example.springboot.entity.Seeker;
import org.example.springboot.service.SeekerService;
import org.example.springboot.utils.TokenUtils;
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

    @GetMapping("/page")
    public Result page(Seeker seeker,  @RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize) {
        if (pageNum == null || pageSize == null) {
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        }
        PageInfo<Seeker> pageInfo = seekerService.pageByCondition(seeker, pageNum, pageSize);
        return Result.success(pageInfo);
    }

    @GetMapping("/get")
    public Result get(){
        Account account = TokenUtils.getCurrentAccount();
        if(account instanceof Seeker) {
            return Result.success(account);
        } else {
            return Result.error(ResultCodeEnum.FORBIDDEN);
        }
    }

    @PutMapping("/update")
    public Result update(@RequestBody Seeker seeker){
        if(seeker == null || seeker.getSeekerId() == null)
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        seeker.setLoginId(null);
        seeker.setPassword(null);
        seekerService.update(seeker);
        return Result.success();
    }
}
