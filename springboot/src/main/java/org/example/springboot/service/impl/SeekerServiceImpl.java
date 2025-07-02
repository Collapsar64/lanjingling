package org.example.springboot.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.common.enums.RoleEnum;
import org.example.springboot.dto.JobBriefInfoDTO;
import org.example.springboot.entity.Account;
import org.example.springboot.entity.Resume;
import org.example.springboot.entity.Seeker;
import org.example.springboot.exception.CustomException;
import org.example.springboot.mapper.SeekerMapper;
import org.example.springboot.service.AccountService;
import org.example.springboot.service.ResumeService;
import org.example.springboot.service.SeekerService;
import org.example.springboot.utils.TokenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
@Service
public class SeekerServiceImpl implements SeekerService {
    @Resource
    private SeekerMapper seekerMapper;

    @Resource
    private AccountService accountService;

    @Autowired
    private ResumeService resumeService;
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
    @Transactional
    @Override
    public void register(String loginId, String password) {
        Seeker seeker = new Seeker();
        seeker.setPhone(loginId);
        seeker.setPassword(password);
        seeker.setLoginId(loginId);
        seeker.setRole(RoleEnum.SEEKER.name());
        accountService.add(seeker);
        this.add(seeker);
        Resume resume = new Resume();
        resume.setSeekerId(seeker.getSeekerId());
        resumeService.add(resume);
    }

    @Override
    public void updatePassword(String loginId, String password) {
        Seeker seeker = seekerMapper.selectByLoginId(loginId);
        accountService.updatePassword(seeker.getAccountId(), password);
    }

    @Override
    public PageInfo<Seeker> pageByCondition(Seeker seeker, Integer pageNum, Integer pageSize) {
        /**
         * 使用PageHelper分页插件，通过startPage自动为SQL加LIMIT
         */
        PageHelper.startPage(pageNum, pageSize);
        // 调用已在XML配置好的动态查询
        List<Seeker> seekers = seekerMapper.selectByCondition(seeker);
        // PageInfo会封装数据列表、总记录数、总页数等信息
        return new PageInfo<>(seekers);
    }

    @Transactional
    @Override
    public void update(Seeker seeker) {
        Account account = this.getBySeekerId(seeker.getSeekerId());
        seeker.setAccountId(account.getAccountId());
        seekerMapper.update(seeker);
    }




}
