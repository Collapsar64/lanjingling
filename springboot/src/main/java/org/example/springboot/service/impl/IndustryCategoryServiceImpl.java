package org.example.springboot.service.impl;

import org.example.springboot.dto.IndustryPosition;
import org.example.springboot.entity.IndustryCategory;
import org.example.springboot.mapper.IndustryCategoryMapper;
import org.example.springboot.service.IndustryCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class IndustryCategoryServiceImpl implements IndustryCategoryService {
    @Autowired
    private IndustryCategoryMapper industryCategoryMapper;
    @Override
    public Map<String, List<String>> getIndustryPositionMap() {
        List<IndustryPosition> list = industryCategoryMapper.getIndustryPositionMap();

        // 按行业分组，收集所有职位到List中
        return list.stream()
                .collect(Collectors.groupingBy(
                        IndustryPosition::getIndustry,
                        Collectors.mapping(
                                IndustryPosition::getPosition,
                                Collectors.toList()
                        )
                ));
    }
}
