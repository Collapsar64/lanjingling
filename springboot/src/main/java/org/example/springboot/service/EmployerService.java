package org.example.springboot.service;

import org.example.springboot.entity.Employer;
import org.example.springboot.entity.Seeker;

import java.util.List;

public interface EmployerService {
    /**
     * 新增一台哦记录到employer表和account表
     * @param employer
     */
    void add(Employer employer);

    /**
     * 根据employerId查找项目
     * @param employerId
     * @return Employer
     */
    Employer getByEmployerId(Integer employerId);

    /**
     * 查找所有Employer
     * @return List<Employer>
     */
    List<Employer> listAll();

    /**
     * 条件查询Employer
     * @param employer
     * @return List<Employer>
     */
    List<Employer> listByCondition(Employer employer);
}
