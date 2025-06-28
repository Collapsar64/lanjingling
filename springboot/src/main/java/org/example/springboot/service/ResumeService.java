package org.example.springboot.service;

import org.example.springboot.dto.ResumeDTO;
import org.example.springboot.entity.IndustryCategory;
import org.example.springboot.entity.Resume;

import java.util.List;

public interface ResumeService {
    /**
     * 根据resumeId查找单个Resume
     * @return Resume
     */
    Resume getById(Integer id);

    /**
     * 根据seekerId查找所有属于该Seeker的Resume
     * @return List<Resume>
     */
    List<Resume> listBySeekerId(Integer seekerId);

    /**
     * 更新resume表。
     * resume中必须包含resumeId作为匹配条件
     * Resume对象中值不为null的都要更新
     */
    void update(Resume resume);

    /**
     * 根据resumeId删除单个Resume
     */
    void deleteById(Integer id);

    /**
     * 添加一条新的resume
     */
    void add(Resume resume);

    ResumeDTO getDetail(Integer seekerId);

    Resume getBySeekerId(Integer seekerId);
}
