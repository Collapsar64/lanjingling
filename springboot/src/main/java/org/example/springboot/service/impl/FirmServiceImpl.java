package org.example.springboot.service.impl;

import org.example.springboot.entity.Firm;
import org.example.springboot.mapper.FirmMapper;
import org.example.springboot.service.FirmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FirmServiceImpl implements FirmService {

    @Autowired
    private FirmMapper firmMapper;

    @Override
    public void add(Firm firm) {
        firmMapper.add(firm);
    }

    @Override
    public void deleteByFirmId(Integer firmId) {
        firmMapper.deleteByFirmId(firmId);
    }

    @Override
    public Firm getByFirmId(Integer firmId) {
        return firmMapper.getByFirmId(firmId);
    }

    @Override
    public List<Firm> listAll() {
        return firmMapper.listAll();
    }

    @Override
    public void update(Firm firm) {
        firmMapper.update(firm);
    }
}
