package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.dto.JobBriefInfoDTO;
import org.example.springboot.dto.JobDetailDTO;
import org.example.springboot.entity.Firm;
import org.example.springboot.entity.Job;

import java.util.List;

@Mapper
public interface JobMapper {

    int add(Job job);

    int deleteById(Integer id);

    List<Job> listAll();

    List<Job> listByEmployerId(Integer employerId);

    List<Job> listByCondition(Job jobCondition, Firm firmCondition);

    Job getById(Integer id);

    int update(Job job);

    void addViewCount(Integer jobId);

    List<JobBriefInfoDTO> selectJobBriefInfo(JobBriefInfoDTO jobBriefInfoDTO);

    List<JobBriefInfoDTO> selectJobBriefByIds(List<Integer> jobIds);
}
