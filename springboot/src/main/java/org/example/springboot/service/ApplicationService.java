package org.example.springboot.service;

import org.example.springboot.common.enums.ApplicationStatus;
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
}
