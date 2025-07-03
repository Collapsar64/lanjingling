package org.example.springboot.controller;

import org.example.springboot.common.Result;
import org.example.springboot.common.enums.FirmApplicationStatus;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.entity.Firm;
import org.example.springboot.entity.FirmApplication;
import org.example.springboot.service.FirmApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/firmApplication")
public class FirmApplicationController {

    @Autowired
    FirmApplicationService firmApplicationService;

    @PostMapping("/add")
    public Result add(@RequestBody FirmApplication firmApplication) {
        if(firmApplication == null
        || firmApplication.getEmployerId() == null)
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        firmApplicationService.add(firmApplication);
        return Result.success(firmApplication.getId());
    }

    @DeleteMapping("/delete")
    public Result delete(Integer id){
        if(id == null){
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        }
        firmApplicationService.delete(id);
        return Result.success();
    }

    @GetMapping("/get/{id}")
    public Result get(@PathVariable Integer id) {
        if(id == null)
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        FirmApplication firmApplication = firmApplicationService.getById(id);
        return Result.success(firmApplication);
    }

    @GetMapping("getByEmployerId/{id}")
    public Result getByEmployerId(@PathVariable Integer id){
        FirmApplication firmApplication = firmApplicationService.getByEmployerId(id);
        if (firmApplication == null)
            return Result.error("404", "资源不存在");
        return Result.success(firmApplication);
    }

    @GetMapping("/list")
    public Result list() {
        List<FirmApplication> list = firmApplicationService.listAll();
        return Result.success(list);
    }

    @PutMapping("/update")
    public Result update(@RequestBody FirmApplication firmApplication){
        if(firmApplication == null || firmApplication.getId() == null)
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        firmApplicationService.update(firmApplication);
        return Result.success();
    }

    @PutMapping("/setStatus")
    public Result setStatus(Integer id, FirmApplicationStatus status, Integer adminId){
        if(id == null || status == null || adminId == null)
            return Result.error(ResultCodeEnum.PARAM_LOST_ERROR);
        firmApplicationService.setStatus(id, status, adminId);
        return Result.success();
    }
}
