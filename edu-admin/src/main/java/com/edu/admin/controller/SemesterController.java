package com.edu.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.common.result.Result;
import com.edu.admin.dto.SemesterDTO;
import com.edu.admin.service.SemesterService;
import com.edu.admin.vo.SemesterVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/semester")
@RequiredArgsConstructor
public class SemesterController {

    private final SemesterService semesterService;

    @GetMapping("/page")
    public Result<IPage<SemesterVO>> getPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(semesterService.getPage(page, size));
    }

    @GetMapping("/list")
    public Result<List<SemesterVO>> getAllSemesters() {
        return Result.success(semesterService.getAllSemesters());
    }

    @GetMapping("/current")
    public Result<SemesterVO> getCurrent() {
        return Result.success(semesterService.getCurrent());
    }

    @GetMapping("/{id}")
    public Result<SemesterVO> getById(@PathVariable String id) {
        return Result.success(semesterService.getById(id));
    }

    @PostMapping
    public Result<Void> add(@RequestBody SemesterDTO dto) {
        semesterService.add(dto);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody SemesterDTO dto) {
        semesterService.update(dto);
        return Result.success();
    }

    @PutMapping("/current/{id}")
    public Result<Void> setCurrent(@PathVariable String id) {
        semesterService.setCurrent(id);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        semesterService.delete(id);
        return Result.success();
    }
}
