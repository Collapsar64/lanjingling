package org.example.springboot.service;

import com.github.pagehelper.PageInfo;
import org.example.springboot.entity.Account;
import org.example.springboot.entity.Seeker;

import java.util.List;

public interface SeekerService {
    /**
     * 新增一条记录到seeker表和account表
     * @param seeker
     */
    void add(Seeker seeker);

    /**
     * 根据SeekerId查找Seeker
     * @param seekerId
     * @return
     */
    Seeker getBySeekerId(Integer seekerId);

    /**
     * 查出所有Seeker
     * @return List<Seeker>
     */
    List<Seeker> listAll();

    /**
     * 条件查询seeker
     * @param seeker
     * @return
     */
    List<Seeker> listByCondition(Seeker seeker);

    String login(String loginId, String password);

    void register(String loginId, String password);

    void updatePassword(String loginId, String password);

    /**
     * 分页条件查询
     * @param seeker 查询条件
     * @param pageNum 当前页码
     * @param pageSize 每页条数
     * @return 分页对象 PageInfo
     */
    PageInfo<Seeker> pageByCondition(Seeker seeker, Integer pageNum, Integer pageSize);
}
