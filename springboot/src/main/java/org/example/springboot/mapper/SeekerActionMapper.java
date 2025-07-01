package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.springboot.entity.SeekerAction;

import java.util.List;

@Mapper
public interface SeekerActionMapper {

    @Select("select * from seeker_action where seeker_id = #{seekerId}")
    List<SeekerAction> selectBySeekerId(Integer seekerId);

    @Select("select * from seeker_action where job_id = #{jobId}")
    List<SeekerAction> selectByJobId(Integer jobId);
    @Select("select * from seeker_action where seeker_id = #{seekerId} and job_id = #{jobId}")
    List<SeekerAction> selectBySeekerIdAndJobId(@Param("seekerId") Integer seekerId,
                                                @Param("jobId") Integer jobId);
    @Insert("INSERT INTO seeker_action (seeker_id, job_id, action_type) " +
            "VALUES (#{seekerId}, #{jobId}, #{actionType})")
    void insert(SeekerAction action);
}
