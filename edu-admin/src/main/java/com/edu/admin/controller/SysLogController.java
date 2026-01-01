package com.edu.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.common.result.Result;
import com.edu.admin.service.SysLogService;
import com.edu.admin.vo.SysLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/log")
@RequiredArgsConstructor
public class SysLogController {

    private final SysLogService logService;

    @GetMapping("/page")
    public Result<IPage<SysLogVO>> getPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            String username, String operation, Integer status) {
        return Result.success(logService.getPage(page, size, username, operation, status));
    }

    @DeleteMapping("/clear/{days}")
    public Result<Void> clear(@PathVariable int days) {
        logService.clearBefore(days);
        return Result.success();
    }
}