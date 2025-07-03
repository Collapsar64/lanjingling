package org.example.springboot.service.impl;

import org.example.springboot.common.enums.FirmApplicationStatus;
import org.example.springboot.entity.FirmApplication;
import org.example.springboot.mapper.FirmApplicationMapper;
import org.example.springboot.service.FirmApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FirmApplicationServiceImpl implements FirmApplicationService {
    @Autowired
    FirmApplicationMapper firmApplicationMapper;
    @Override
    public List<FirmApplication> listAll() {
        return firmApplicationMapper.selectAll();
    }

    @Override
    public FirmApplication getById(Integer id) {
        return firmApplicationMapper.selectById(id);
    }

    @Override
    public void add(FirmApplication firmApplication) {
        firmApplicationMapper.insert(firmApplication);
    }

    @Override
    public void update(FirmApplication firmApplication) {
        firmApplicationMapper.update(firmApplication);
    }

    @Override
    public void setStatus(Integer id, FirmApplicationStatus status, Integer adminId) {
        FirmApplication firmApplication = new FirmApplication();
        firmApplication.setId(id);
        firmApplication.setStatus(status);
        firmApplication.setAdminId(adminId);
        this.update(firmApplication);
    }

    @Override
    public void delete(Integer id) {
        firmApplicationMapper.delete(id);
    }

    @Override
    public FirmApplication getByEmployerId(Integer employerId) {
        return firmApplicationMapper.selectByEmployerId(employerId);
    }
}
