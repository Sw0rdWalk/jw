package com.edu.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.common.result.Result;
import com.edu.admin.dto.ScheduleDTO;
import com.edu.admin.service.ScheduleService;
import com.edu.admin.vo.ScheduleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/schedule")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @GetMapping("/page")
    public Result<IPage<ScheduleVO>> getPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            String semesterId, Long unitId) {
        return Result.success(scheduleService.getPage(page, size, semesterId, unitId));
    }

    @GetMapping("/unit/{unitId}")
    public Result<List<ScheduleVO>> getByUnitId(@PathVariable Long unitId) {
        return Result.success(scheduleService.getByUnitId(unitId));
    }

    @PostMapping
    public Result<Void> add(@RequestBody ScheduleDTO dto) {
        scheduleService.add(dto);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody ScheduleDTO dto) {
        scheduleService.update(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        scheduleService.delete(id);
        return Result.success();
    }
}