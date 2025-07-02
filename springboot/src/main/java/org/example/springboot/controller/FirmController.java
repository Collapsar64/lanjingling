package org.example.springboot.controller;
import cn.hutool.core.util.ObjectUtil;
import jakarta.annotation.Resource;
import org.example.springboot.common.Result;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.common.enums.RoleEnum;
import org.example.springboot.entity.Account;
import org.example.springboot.entity.Firm;
import org.example.springboot.service.FirmService;
import org.example.springboot.utils.TokenUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/firm")
public class FirmController {

    @Resource
    FirmService firmService;

    @PostMapping("/add")
    public Result add(@RequestBody Firm firm){
        firmService.add(firm);
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result delete(Integer firmId){
        if(firmId == null)
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        Account account = TokenUtils.getCurrentAccount();
        String a = account.getRole();
        System.out.println(a);
        if(account.getRole() .equals( RoleEnum.ADMIN.name())){
            firmService.deleteByFirmId(firmId);
        } else {
            return Result.error(ResultCodeEnum.FORBIDDEN);
        }
        return Result.success();
    }

    @GetMapping("/get")
    public Result get(Integer firmId){
        if(firmId == null)
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        Firm firm = firmService.getByFirmId(firmId);
        if(firm == null)
            return Result.error("404", "资源不存在");
        return Result.success(firm);
    }

    @GetMapping("listAll")
    public Result listAll() {
        List<Firm> list = firmService.listAll();
        if(list == null || list.isEmpty())
            return  Result.error("404", "资源不存在");
        return Result.success(list);
    }

    @PutMapping("update")
    public Result update(@RequestBody Firm firm){
        if (ObjectUtil.isEmpty(firm) || ObjectUtil.isEmpty(firm.getFirmId()))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        firmService.update(firm);
        return Result.success();
    }
}
