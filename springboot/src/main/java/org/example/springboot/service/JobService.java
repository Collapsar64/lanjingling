package org.example.springboot.service;

import com.github.pagehelper.PageInfo;
import org.example.springboot.dto.JobBriefInfoDTO;
import org.example.springboot.dto.JobDetailDTO;
import org.example.springboot.entity.Employer;
import org.example.springboot.entity.Firm;
import org.example.springboot.entity.Job;

import java.util.List;

public interface JobService {
    /**
     * 新增一项job到job表
     */
    void add(Job job);
    /**
     * 根据jobId删除一个job
     */
    void deleteById(Integer id);

    /**
     * 查出所有job
     * @return List<Job>
     */
    List<Job> listAll();

    /**
     * 根据EmployerId查出所有job
     * @return List<Job>
     */
    List<Job> listByEmployerId(Integer employerId);

    /**
     * 根据jobCondition和firmCondition查出所有Job
     * @return List<Job>
     */
    List<Job> listByCondition(Job jobCondition, Firm firmCondition);

    /**
     * 根据jobId查出单个job
     * @return List<Job>
     */
    Job getById(Integer id);

    /**
     * 更新job表中一项记录。
     * job中必须包含jobId作为匹配条件
     * Job对象中值不为null的都要更新
     */
    void update(Job job);

    /**
     * 增加job的浏览量，即job表中某项的view_count+1
     * @param jobId
     */
    void addViewCount(Integer jobId);

    List<JobBriefInfoDTO> listJobBriefInfo(JobBriefInfoDTO jobBriefInfoDTO);

    /**
     * 分页查询职位简要信息
     * @param jobBriefInfoDTO 查询条件
     * @param pageNum 当前页码，从1开始
     * @param pageSize 每页记录数
     * @return PageInfo<JobBriefInfoDTO>
     */
    PageInfo<JobBriefInfoDTO> pageJobBriefInfo(JobBriefInfoDTO jobBriefInfoDTO, Integer pageNum, Integer pageSize);

    /**
     * 根据jobId查询职位的详细信息，包括岗位、企业、雇主信息
     * @param jobId
     * @return JobDetailDTO
     */
    JobDetailDTO getJobDetail(Integer jobId);

    List<JobBriefInfoDTO> selectByIds(List<Integer> ids);
}
