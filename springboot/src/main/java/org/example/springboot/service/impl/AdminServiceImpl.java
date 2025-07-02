package org.example.springboot.service.impl;

import cn.hutool.core.util.ObjectUtil;
import jakarta.annotation.Resource;
import org.apache.ibatis.annotations.Select;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.common.enums.RoleEnum;
import org.example.springboot.entity.Account;
import org.example.springboot.entity.Admin;
import org.example.springboot.entity.Seeker;
import org.example.springboot.exception.CustomException;
import org.example.springboot.mapper.AdminMapper;
import org.example.springboot.service.AdminService;
import org.example.springboot.utils.TokenUtils;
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
    public String login(String loginId, String password) {
        Admin admin = adminMapper.selectByLoginId(loginId);
        if (ObjectUtil.isNull(admin)) {
            throw new CustomException(ResultCodeEnum.USER_NOT_EXIST_ERROR);
        }
        if (!admin.getPassword().equals(password)) {
            throw new CustomException(ResultCodeEnum.USER_ACCOUNT_ERROR);
        }
        // 生成token
        String tokenData = admin.getAdminId() + "-" + RoleEnum.ADMIN.name();
        return TokenUtils.createToken(tokenData, admin.getPassword());
    }

    @Override
    public Admin getByAccountId(Integer accountId) {
        return adminMapper.selectByAccountId(accountId);
    }
    public Admin getByLoginId(String loginId) {
        return adminMapper.selectByLoginId(loginId);
    }
}
