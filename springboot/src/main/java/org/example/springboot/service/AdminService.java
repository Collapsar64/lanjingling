package org.example.springboot.service;

import org.example.springboot.entity.Account;
import org.example.springboot.entity.Admin;

public interface AdminService {
    Admin getByAdminId(Integer AccountId);

    Admin getByAccountId(Integer accountId);

    String login(Account account);

}
