package org.example.springboot.service;

import org.example.springboot.entity.Firm;

import java.util.List;

public interface FirmService {
    /**
     * 添加一条记录到firm表
     * @param firm
     */
    void add(Firm firm);

    /**
     * 根据firmId删除firm表的记录
     * @param firmId
     */
    void deleteByFirmId(Integer firmId);

    /**
     * 根据firmId查找一条记录
     * @param firmId
     * @return
     */
    Firm getByFirmId(Integer firmId);

    /**
     * 查出所有firm记录
     * @return List<Firm>
     */
    List<Firm> listAll();

    /**
     * 更新firm表中一项记录。
     * firm中必须包含firmId作为匹配条件
     * Firm对象中值不为null的都要更新
     * @param firm
     */
    void update(Firm firm);
}
