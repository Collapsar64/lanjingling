package org.example.springboot.service;

import org.example.springboot.entity.Seeker;

import java.util.List;

public interface SeekerService {
    /**
     * 新增一台哦记录到seeker表
     * @param seeker
     */
    void add(Seeker seeker);
    Seeker getBySeekerId();
    Seeker listAllSeekerId();
    List<Seeker> listByCondition();

}
