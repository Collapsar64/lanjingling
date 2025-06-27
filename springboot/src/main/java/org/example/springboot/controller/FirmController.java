package org.example.springboot.controller;
import cn.hutool.core.util.ObjectUtil;
import jakarta.annotation.Resource;
import org.example.springboot.common.Result;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.common.enums.RoleEnum;
import org.example.springboot.entity.Firm;
import org.example.springboot.service.FirmService;
import org.example.springboot.utils.TokenUtils;
import org.springframework.web.bind.annotation.*;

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
        RoleEnum role = TokenUtils.getCurrentRole();
        if(role == RoleEnum.ADMIN){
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
        return Result.success(firmService.getByFirmId(firmId));
    }

    @GetMapping("listAll")
    public Result listAll(){
        return Result.success(firmService.listAll());
    }

    @PutMapping("update")
    public Result update(@RequestBody Firm firm){
        if (ObjectUtil.isEmpty(firm) || ObjectUtil.isEmpty(firm.getFirmId()))
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        firmService.update(firm);
        return Result.success();
    }
}
