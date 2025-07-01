package org.example.springboot.controller;

import jakarta.annotation.Resource;
import org.example.springboot.common.Result;
import org.example.springboot.service.IndustryCategoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("industry")
public class IndustryController {
    @Resource
    IndustryCategoryService industryCategoryService;

    @GetMapping("/categoryMap")
    public Result categoryMap() {
        Map<String, List<String>> map = industryCategoryService.getIndustryPositionMap();
        return Result.success(map);
    }

}
