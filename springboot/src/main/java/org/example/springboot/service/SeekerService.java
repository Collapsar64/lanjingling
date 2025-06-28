package org.example.springboot.service;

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
}
