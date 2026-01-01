package com.edu.admin.service;

import java.util.Map;

public interface StatisticsService {
    
    /**
     * 获取仪表盘统计数据
     * @param role 用户角色
     * @param userId 用户ID（学号/工号）
     * @return 统计数据Map
     */
    Map<String, Object> getDashboardStats(String role, String userId);
}
