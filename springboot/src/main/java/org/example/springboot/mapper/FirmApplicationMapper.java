package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.FirmApplication;

import java.util.List;

@Mapper
public interface FirmApplicationMapper {

    List<FirmApplication> selectAll();

    void insert(FirmApplication firmApplication);

    FirmApplication selectById(Integer id);

    void update(FirmApplication firmApplication);

    void delete(Integer id);

    FirmApplication selectByEmployerId(Integer employer);
}
