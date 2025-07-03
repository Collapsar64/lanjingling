package org.example.springboot.service;

import com.github.pagehelper.PageInfo;
import org.example.springboot.common.enums.EmployerStatus;
import org.example.springboot.entity.Employer;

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

    String login(String loginId, String password);

    void register(String loginId, String password);

    /**
     * 分页条件查询Employer
     * @param employer 条件实体
     * @param pageNum 当前页码，从1开始
     * @param pageSize 每页条数
     * @return PageInfo<Employer>
     */
    PageInfo<Employer> pageByCondition(Employer employer, int pageNum, int pageSize);

    void update(Employer employer);

    void approve(Integer employerId, EmployerStatus status, Integer opId);


    PageInfo<Employer> approvedList(Employer employer, Integer pageNum, Integer pageSize);

    void workAdd(Integer opId, Integer num);
}
