package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.Admin;

@Mapper
public interface AdminMapper {
    Admin selectByAccountId(Integer accountId);
    Admin selectByAdminId(Integer adminId);
    Admin selectByLoginId(String loginId);
}
