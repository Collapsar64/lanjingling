package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.Province;

import java.util.Map;

@Mapper
public interface ProvinceMapper {
    Map<String, String> getProvinceCityMap();
}
