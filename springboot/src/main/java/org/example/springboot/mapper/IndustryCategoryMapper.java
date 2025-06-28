package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.IndustryCategory;

import java.util.Map;

@Mapper
public interface IndustryCategoryMapper {
    Map<String, String> getIndustryPositionMap();
}
