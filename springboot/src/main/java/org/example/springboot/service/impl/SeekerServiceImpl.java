package org.example.springboot.service.impl;

import cn.hutool.core.util.ObjectUtil;
import jakarta.annotation.Resource;
import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.common.enums.RoleEnum;
import org.example.springboot.entity.Account;
import org.example.springboot.entity.Seeker;
import org.example.springboot.exception.CustomException;
import org.example.springboot.mapper.SeekerMapper;
import org.example.springboot.service.AccountService;
import org.example.springboot.service.SeekerService;
import org.example.springboot.utils.TokenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class SeekerServiceImpl implements SeekerService {
    @Resource
    private SeekerMapper seekerMapper;

    @Resource
    private AccountService accountService;
    @Override
    public void add(Seeker seeker) {
        seekerMapper.insert(seeker);
    }

    @Override
    public Seeker getBySeekerId(Integer seekerId) {
        return seekerMapper.selectBySeekerId(seekerId);
    }

    @Override
    public List<Seeker> listAll() {
        return seekerMapper.selectAll();
    }

    @Override
    public List<Seeker> listByCondition(Seeker seeker) {
        return null;
    }

    @Override
    public String login(String loginId, String password) {
        Seeker seeker = seekerMapper.selectByLoginId(loginId);
        if (ObjectUtil.isNull(seeker)) {
            throw new CustomException(ResultCodeEnum.USER_NOT_EXIST_ERROR);
        }
        if (!seeker.getPassword().equals(password)) {
            throw new CustomException(ResultCodeEnum.USER_ACCOUNT_ERROR);
        }
        // 生成token
        String tokenData = seeker.getSeekerId() + "-" + RoleEnum.SEEKER.name();
        return TokenUtils.createToken(tokenData, seeker.getPassword());
    }

    @Override
    public void register(String loginId, String password) {
        Seeker seeker = new Seeker();
        seeker.setPhone(loginId);
        seeker.setPassword(password);
        seeker.setLoginId(loginId);
        accountService.add(seeker);
        this.add(seeker);
    }

    @Override
    public void updatePassword(String loginId, String password) {
        Seeker seeker = seekerMapper.selectByLoginId(loginId);
        accountService.updatePassword(seeker.getAccountId(), password);
    }
}
