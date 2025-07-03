package org.example.springboot.service;

import jdk.jshell.Snippet;
import org.example.springboot.common.enums.FirmApplicationStatus;
import org.example.springboot.entity.FirmApplication;

import java.util.List;

public interface FirmApplicationService {
    List<FirmApplication> listAll();
    FirmApplication getById(Integer id);
    void add(FirmApplication firmApplication);
    void update(FirmApplication firmApplication);
    void setStatus(Integer id, FirmApplicationStatus status, Integer adminId);
    void delete(Integer id);

    FirmApplication getByEmployerId(Integer employerId);
}
