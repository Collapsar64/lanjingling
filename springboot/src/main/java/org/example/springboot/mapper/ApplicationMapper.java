package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.common.enums.ApplicationStatus;
import org.example.springboot.dto.ApplicationBriefDTO;
import org.example.springboot.dto.ApplicationDTO;
import org.example.springboot.dto.condition.ApplicationCondition;
import org.example.springboot.entity.Application;

import java.util.List;

@Mapper
public interface ApplicationMapper {

    int add(Application application);

    int deleteById(Integer id);

    List<Application> listBySeekerId(Integer seekerId);

    List<Application> listByJobId(Integer jobId);

    int update(Application application);

    void setStatus(Integer applicationId, ApplicationStatus status);

    void setCheckEmployer(Integer applicationId, Boolean flag);

    void setCheckSeeker(Integer applicationId, Boolean flag);

    List<Application> listBySeekerIdPage(Integer seekerId, Integer offset, Integer pageSize);

    List<Application> listByJobIdPage(Integer jobId, Integer offset, Integer pageSize);


    List<ApplicationBriefDTO> selectBriefBySeekerId(Integer seekerId);

    List<ApplicationDTO> selectInApplicationAndSeekerAndJob(ApplicationDTO condition);
}
