package com.edu.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.common.result.Result;
import com.edu.admin.dto.TrainingPlanDTO;
import com.edu.admin.service.TrainingPlanService;
import com.edu.admin.vo.TrainingPlanVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/training-plan")
@RequiredArgsConstructor
public class TrainingPlanController {

    private final TrainingPlanService planService;

    @GetMapping("/page")
    public Result<IPage<TrainingPlanVO>> getPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            String majorId, Integer grade, Integer semesterNo) {
        return Result.success(planService.getPage(page, size, majorId, grade, semesterNo));
    }

    @GetMapping("/list")
    public Result<List<TrainingPlanVO>> getByMajorAndGrade(
            @RequestParam String majorId,
            @RequestParam Integer grade) {
        return Result.success(planService.getByMajorAndGrade(majorId, grade));
    }

    @GetMapping("/{id}")
    public Result<TrainingPlanVO> getById(@PathVariable Long id) {
        return Result.success(planService.getById(id));
    }

    @PostMapping
    public Result<Void> add(@RequestBody TrainingPlanDTO dto) {
        planService.add(dto);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody TrainingPlanDTO dto) {
        planService.update(dto);
        return Result.success();
    }

    @PostMapping("/batch")
    public Result<Void> batchAdd(@RequestBody List<TrainingPlanDTO> dtoList) {
        planService.batchAdd(dtoList);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        planService.delete(id);
        return Result.success();
    }
}