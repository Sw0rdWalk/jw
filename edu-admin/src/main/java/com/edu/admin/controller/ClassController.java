package com.edu.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.common.result.Result;
import com.edu.admin.dto.ClassDTO;
import com.edu.admin.service.ClassInfoService;
import com.edu.admin.vo.ClassVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/class")
@RequiredArgsConstructor
public class ClassController {

    private final ClassInfoService classInfoService;

    @GetMapping("/page")
    public Result<IPage<ClassVO>> getPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String name,
            String majorId) {
        // 兼容前端传递的keyword参数
        String nameParam = org.springframework.util.StringUtils.hasText(keyword) ? keyword : name;
        return Result.success(classInfoService.getPage(page, size, nameParam, majorId));
    }

    @GetMapping("/list")
    public Result<List<ClassVO>> getAllClasses(@RequestParam(required = false) String majorId) {
        return Result.success(classInfoService.getAllClasses(majorId));
    }

    @GetMapping("/{id}")
    public Result<ClassVO> getById(@PathVariable String id) {
        return Result.success(classInfoService.getById(id));
    }

    @PostMapping
    public Result<Void> add(@RequestBody ClassDTO dto) {
        classInfoService.add(dto);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody ClassDTO dto) {
        classInfoService.update(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        classInfoService.delete(id);
        return Result.success();
    }
}
