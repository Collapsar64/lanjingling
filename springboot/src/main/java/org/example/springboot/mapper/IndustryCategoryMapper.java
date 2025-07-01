package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.dto.IndustryPosition;
import org.example.springboot.entity.IndustryCategory;

import java.util.List;
import java.util.Map;

@Mapper
public interface IndustryCategoryMapper {
    List<IndustryPosition> getIndustryPositionMap();
}
