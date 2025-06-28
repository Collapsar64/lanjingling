package org.example.springboot.service;

import org.example.springboot.entity.Resume;
import org.example.springboot.entity.WorkExperience;

import java.util.List;

public interface WorkExperienceService {
    /**
     * 根据seekerId查找所有属于该Seeker的WorkExperience
     * @return List<WorkExperience>
     */
    List<WorkExperience> listByResumeId(Integer resumeId);

    /**
     * 更新work_experience表中一项记录。
     * workExperience中必须包含workExperienceId作为匹配条件
     * WorkExperience对象中值不为null的都要更新
     */
    void update(WorkExperience workExperience);

    /**
     * 根据workExperienceId删除单个WorkExperience
     */
    void deleteById(Integer id);

    /**
     * 添加一条新的WorkExperience
     */
    void add(WorkExperience workExperience);
}
