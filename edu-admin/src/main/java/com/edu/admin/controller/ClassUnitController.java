package com.edu.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.common.result.Result;
import com.edu.admin.dto.ClassUnitDTO;
import com.edu.admin.service.ClassUnitService;
import com.edu.admin.vo.ClassUnitVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/class-unit")
@RequiredArgsConstructor
public class ClassUnitController {

    private final ClassUnitService classUnitService;

    @GetMapping("/page")
    public Result<IPage<ClassUnitVO>> getPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            String courseId, String teacherId, String semesterId) {
        // 自动注入当前教师ID
        if (com.edu.admin.common.util.SecurityUtil.isTeacher()) {
            teacherId = com.edu.admin.common.util.SecurityUtil.getCurrentUsername();
        }
        return Result.success(classUnitService.getPage(page, size, courseId, teacherId, semesterId));
    }

    @GetMapping("/list")
    public Result<java.util.List<ClassUnitVO>> getList(String semesterId) {
        return Result.success(classUnitService.getList(semesterId));
    }

    @GetMapping("/{id}")
    public Result<ClassUnitVO> getById(@PathVariable Long id) {
        return Result.success(classUnitService.getById(id));
    }

    @PostMapping
    public Result<Void> add(@RequestBody ClassUnitDTO dto) {
        classUnitService.add(dto);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody ClassUnitDTO dto) {
        classUnitService.update(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        classUnitService.delete(id);
        return Result.success();
    }
}