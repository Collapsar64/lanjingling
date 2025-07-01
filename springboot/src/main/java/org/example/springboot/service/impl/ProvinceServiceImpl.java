package org.example.springboot.service.impl;


import org.example.springboot.dto.IndustryPosition;
import org.example.springboot.dto.ProvinceCity;
import org.example.springboot.entity.Province;
import org.example.springboot.mapper.ProvinceMapper;
import org.example.springboot.service.ProvinceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProvinceServiceImpl implements ProvinceService {

    @Autowired
    private ProvinceMapper provinceMapper;
    @Override
    public Map<String, List<String>> getProvinceCityMap(){
        List<ProvinceCity> list = provinceMapper.getProvinceCityMap();
        // 按行业分组，收集所有职位到List中
        return list.stream()
                .collect(Collectors.groupingBy(
                        ProvinceCity::getProvince,
                        Collectors.mapping(
                                ProvinceCity::getCity,
                                Collectors.toList()
                        )
                ));
    }
}
