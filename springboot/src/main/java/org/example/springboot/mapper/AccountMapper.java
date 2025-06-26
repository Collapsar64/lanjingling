package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.Account;
@Mapper
public interface AccountMapper {
    void insert(Account account);
}
