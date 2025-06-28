package org.example.springboot.service.impl;


import org.example.springboot.entity.Province;
import org.example.springboot.mapper.ProvinceMapper;
import org.example.springboot.service.ProvinceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ProvinceServiceImpl implements ProvinceService {

    @Autowired
    private ProvinceMapper provinceMapper;
    @Override
    public Map<String, String> getProvinceCityMap(){return provinceMapper.getProvinceCityMap();}
}
