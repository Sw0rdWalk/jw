package com.edu.admin.controller;

import com.edu.admin.common.result.Result;
import com.edu.admin.common.util.SecurityUtil;
import com.edu.admin.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    /**
     * 获取仪表盘统计数据，根据当前用户角色返回不同数据
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboardStats() {
        String role = SecurityUtil.getCurrentUserRole();
        String userId = SecurityUtil.getCurrentUsername();
        
        Map<String, Object> stats = statisticsService.getDashboardStats(role, userId);
        return Result.success(stats);
    }
}
