package org.example.springboot.service;

import org.example.springboot.common.enums.ApplicationStatus;
import org.example.springboot.dto.ApplicationBriefDTO;
import org.example.springboot.dto.ApplicationDTO;
import org.example.springboot.dto.condition.ApplicationCondition;
import org.example.springboot.entity.Application;

import java.util.List;

public interface ApplicationService {
    /**
     * 填加一条application
     * @param application
     */
    void add(Application application);

    /**
     * 根据applicationId删除一条记录
     * @param id
     */
    void deleteById(Integer id);

    /**
     * 根据seekerId查找该Seeker的所有application
     * @param seekerId
     * @return List<Application>
     */
    List<Application> listBySeekerId(Integer seekerId);

    /**
     * 根据jobId查找该Job的所有application
     * @param jobId
     * @return List<Application>
     */
    List<Application> listByJobId(Integer jobId);

    /**
     * 更新application表中一项记录。
     * application中必须包含applicationId作为匹配条件
     * Application对象中值不为null的都要更新
     * @param application
     */
    void update(Application application);

    /**
     * 设置application表中的status
     * @param applicationId
     * @param status
     */
    void setStatus(Integer applicationId, ApplicationStatus status);

    /**
     * 设置application表中的check_employer
     * @param applicationId
     * @param flag
     */
    void setCheckEmployer(Integer applicationId, Boolean flag);

    /**
     * 设置application表中的check_seeker
     * @param applicationId
     * @param flag
     */
    void setCheckSeeker(Integer applicationId, Boolean flag);

    /**
     * 分页查询指定求职者的申请记录
     * @param seekerId 求职者ID
     * @param pageNum 当前页码，从1开始
     * @param pageSize 每页条数
     * @return 当前页的申请列表
     */
    List<Application> listBySeekerIdPage(Integer seekerId, Integer pageNum, Integer pageSize);

    /**
     * 分页查询指定岗位下的申请记录
     * @param jobId 岗位ID
     * @param pageNum 当前页码，从1开始
     * @param pageSize 每页条数
     * @return 当前页的申请列表
     */
    List<Application> listByJobIdPage(Integer jobId, Integer pageNum, Integer pageSize);

    List<ApplicationBriefDTO> listBriefBySeekerId(Integer seekerId);

    void cancelById(Integer applicationId);

    List<ApplicationDTO> listByCondition(ApplicationDTO condition);

    void addWithRecordAction(Application application);
}
