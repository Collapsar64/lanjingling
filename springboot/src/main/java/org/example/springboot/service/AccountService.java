package org.example.springboot.service;

import org.apache.ibatis.annotations.Update;
import org.example.springboot.entity.Account;
import org.example.springboot.entity.Seeker;

public interface AccountService {
    void add(Account seeker);

   void updatePassword(Integer accountId, String password);

}
