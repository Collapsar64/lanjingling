package org.example.springboot.service;

import java.util.Map;

public interface IndustryCategoryService {
    /**
     * 查询行业-职位字典
     * @return Map<行业，职位>
     */
    Map<String, String> getIndustryPositionMap();
}
