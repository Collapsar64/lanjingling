package org.example.springboot.service.impl;

import org.example.springboot.entity.Employer;
import org.example.springboot.service.EmployerService;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class EmployerServiceImpl implements EmployerService {
    @Override
    public void add(Employer employer) {

    }

    @Override
    public Employer getByEmployerId(Integer employerId) {
        return null;
    }

    @Override
    public List<Employer> listAll() {
        return null;
    }

    @Override
    public List<Employer> listByCondition(Employer employer) {
        return null;
    }
}
