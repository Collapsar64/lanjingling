package org.example.springboot.service.impl;

import org.example.springboot.entity.IndustryCategory;
import org.example.springboot.mapper.IndustryCategoryMapper;
import org.example.springboot.service.IndustryCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class IndustryCategoryServiceImpl implements IndustryCategoryService {
    @Autowired
    private IndustryCategoryMapper industryCategoryMapper;
    @Override
    public Map<String, String> getIndustryPositionMap(){return industryCategoryMapper.getIndustryPositionMap();}
}
