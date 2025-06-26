package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.Seeker;

@Mapper
public interface SeekerMapper {

    Seeker selectByLoginId(String loginId);
    Seeker selectBySeekerId(Integer seekerId);

    void insert(Seeker seeker);
}
