package org.example.springboot.service;

import java.util.List;
import java.util.Map;

public interface ProvinceService {
    /**
     * 查询省份-城市字典
     * @return Map<省份，城市>
     */
    Map<String, List<String>> getProvinceCityMap();
}
