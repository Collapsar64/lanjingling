package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.dto.ProvinceCity;
import org.example.springboot.entity.Province;

import java.util.List;
import java.util.Map;

@Mapper
public interface ProvinceMapper {
    List<ProvinceCity> getProvinceCityMap();
}
