package org.example.springboot.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.example.springboot.common.enums.EmployerStatus;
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

import java.time.LocalDateTime;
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

    @Transactional
    @Override
    public void register(String loginId, String password) {
        Employer employer = new Employer();
        employer.setPassword(password);
        employer.setLoginId(loginId);
        employer.setRole(RoleEnum.EMPLOYER.name());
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


    @Transactional
    @Override
    public void approve(Integer employerId, EmployerStatus status, Integer opId) {
        Employer employer = new Employer();
        employer.setEmployerId(employerId);
        employer.setLevel(1);
        employer.setStatus(status);
        employer.setOpId(opId);
        employer.setDealTime(LocalDateTime.now());

        this.update(employer);
    }

    @Override
    public PageInfo<Employer> approvedList(Employer employer, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Employer> list = employerMapper.selectByOpIdDealt(employer);
        return PageInfo.of(list);
    }

    @Transactional
    @Override
    public void workAdd(Integer opId, Integer num) {
        // 加锁查询（悲观锁）
        List<Integer> records = employerMapper.selectEmptyRecordsForUpdate(opId, num);
        if(records.isEmpty())
            throw new CustomException("1001", "没有可用的记录");
        employerMapper.batchUpdateEmptyOpId(records, opId);
    }
}
