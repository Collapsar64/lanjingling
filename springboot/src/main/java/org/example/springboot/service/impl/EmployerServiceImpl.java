package org.example.springboot.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.common.enums.RoleEnum;
import org.example.springboot.entity.Account;
import org.example.springboot.entity.Employer;
import org.example.springboot.exception.CustomException;
import org.example.springboot.mapper.EmployerMapper;
import org.example.springboot.service.AccountService;
import org.example.springboot.service.EmployerService;
import org.example.springboot.utils.TokenUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Service
public class EmployerServiceImpl implements EmployerService {
    @Resource
    private EmployerMapper employerMapper;

    @Resource
    private AccountService accountService;
    @Override
    public void add(Employer employer) {
        employerMapper.insert(employer);
    }

    @Override
    public Employer getByEmployerId(Integer employerId) {
        return employerMapper.selectByEmployerId(employerId);
    }

    @Override
    public List<Employer> listAll() {
        return employerMapper.selectAll();
    }


    @Override
    public List<Employer> listByCondition(Employer employer) {
        return null;
    }

    @Override
    public String login(String loginId, String password) {
        Employer employer = employerMapper.selectByLoginId(loginId);
        if (ObjectUtil.isNull(employer)) {
            throw new CustomException(ResultCodeEnum.USER_NOT_EXIST_ERROR);
        }
        if (!employer.getPassword().equals(password)) {
            throw new CustomException(ResultCodeEnum.USER_ACCOUNT_ERROR);
        }
        // 生成token
        String tokenData = employer.getEmployerId() + "-" + RoleEnum.EMPLOYER.name();
        return TokenUtils.createToken(tokenData, employer.getPassword());
    }

    @Override
    public void register(String loginId, String password) {
        Employer employer = new Employer();
        employer.setPhone(loginId);
        employer.setPassword(password);
        employer.setLoginId(loginId);
        accountService.add(employer);
        this.add(employer);
    }

    @Override
    public PageInfo<Employer> pageByCondition(Employer employer, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Employer> list = employerMapper.selectByCondition(employer);
        return PageInfo.of(list);
    }

    @Transactional
    @Override
    public void update(Employer employer) {
        Account account = this.getByEmployerId(employer.getEmployerId());
        employer.setAccountId(account.getAccountId());
        employerMapper.update(employer);
    }
}
