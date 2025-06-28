package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;
import org.example.springboot.entity.Account;
@Mapper
public interface AccountMapper {
    void insert(Account account);
    @Update("UPDATE account SET password = #{password} WHERE account_id = #{accountId}")
    void updatePassword(Integer accountId, String password);
}
