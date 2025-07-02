package org.example.springboot.service;

import org.example.springboot.entity.Account;
import org.example.springboot.entity.Admin;

public interface AdminService {
    Admin getByAdminId(Integer AccountId);

    Admin getByAccountId(Integer accountId);
    Admin getByLoginId(String loginId);

    String login(String loginId,String password);

}
