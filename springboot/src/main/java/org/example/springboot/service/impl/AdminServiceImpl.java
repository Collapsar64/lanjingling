package org.example.springboot.service.impl;

import jakarta.annotation.Resource;
import org.apache.ibatis.annotations.Select;
import org.example.springboot.entity.Account;
import org.example.springboot.entity.Admin;
import org.example.springboot.mapper.AdminMapper;
import org.example.springboot.service.AdminService;
import org.springframework.stereotype.Service;

@Service
public class AdminServiceImpl implements AdminService {
    @Resource
    private AdminMapper adminMapper;

    @Override
    public Admin getByAdminId(Integer adminId) {
        return adminMapper.selectByAdminId(adminId);
    }

    @Override
    public String login(Account account) {
        return null;
    }

    @Override
    public Admin getByAccountId(Integer accountId) {
        return adminMapper.selectByAccountId(accountId);
    }
}
