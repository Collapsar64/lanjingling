package org.example.springboot.service.impl;

import org.apache.ibatis.annotations.Select;
import org.example.springboot.entity.SeekerAction;
import org.example.springboot.mapper.SeekerActionMapper;
import org.example.springboot.mapper.SeekerMapper;
import org.example.springboot.service.SeekerActionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.swing.*;
@Service
public class SeekerActionServiceImpl implements SeekerActionService {
    @Autowired
    private SeekerActionMapper seekerActionMapper;
    @Override
    public void add(SeekerAction action) {
        seekerActionMapper.insert(action);
    }
}
