package org.example.springboot.service.impl;

import org.apache.ibatis.annotations.Select;
import org.example.springboot.entity.Account;
import org.example.springboot.entity.Admin;
import org.example.springboot.service.AdminService;
import org.springframework.stereotype.Service;

@Service
public class AdminServiceImpl implements AdminService {
    @Override
    public Admin getByAdminId(Integer AccountId) {
        return null;
    }

    @Override
    public String login(Account account) {
        return null;
    }
}
