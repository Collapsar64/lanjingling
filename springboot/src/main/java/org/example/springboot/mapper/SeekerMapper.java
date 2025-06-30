package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.Seeker;

import java.util.List;

@Mapper
public interface SeekerMapper {

    Seeker selectByLoginId(String loginId);
    Seeker selectBySeekerId(Integer seekerId);

    void insert(Seeker seeker);

    List<Seeker> selectAll();

    List<Seeker> selectByCondition(Seeker seeker);

    void update(Seeker seeker);
}
