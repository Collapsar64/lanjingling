package org.example.springboot.controller;

import jakarta.annotation.Resource;
import org.example.springboot.common.Result;
import org.example.springboot.service.ProvinceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("province")
public class ProvinceController {
    @Resource
    private ProvinceService provinceService;

    @GetMapping("categoryMap")
    public Result category(){
        Map<String, List<String>> map = provinceService.getProvinceCityMap();
        return Result.success(map);
    }

}
