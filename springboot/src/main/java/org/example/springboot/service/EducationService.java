package org.example.springboot.service;

import org.example.springboot.entity.Education;
import org.example.springboot.entity.Resume;
import org.example.springboot.entity.WorkExperience;

import java.util.List;

public interface EducationService {
    /**
     * 根据seekerId查找所有属于该Seeker的Education
     * @return List<Education>
     */
    List<Education> listBySeekerId(Integer seekerId);

    /**
     * 更新education表中一项记录。
     * education中必须包含workExperienceId作为匹配条件
     * Education对象中值不为null的都要更新
     */
    void update(Education education);

    /**
     * 根据educationId删除单个Education
     */
    void deleteById(Integer id);

    /**
     * 添加一条新的Education
     */
    void add(Education education);
}
