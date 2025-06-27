package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.Firm;

import java.util.List;

@Mapper
public interface FirmMapper {
    int add(Firm firm);

    int deleteByFirmId(Integer firmId);

    Firm getByFirmId(Integer firmId);

    List<Firm> listAll();

    int update(Firm firm);
}
