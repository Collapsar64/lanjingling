package org.example.springboot.service.impl;

import jakarta.annotation.Resource;
import org.example.springboot.entity.Account;
import org.example.springboot.mapper.AccountMapper;
import org.example.springboot.service.AccountService;
import org.springframework.stereotype.Service;

@Service
public class AccountServiceImpl implements AccountService {
    @Resource
    AccountMapper accountMapper;
    @Override
    public void add(Account account) {
        accountMapper.insert(account);
    }
}
