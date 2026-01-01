package com.edu.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.common.result.Result;
import com.edu.admin.dto.ClassroomDTO;
import com.edu.admin.service.ClassroomService;
import com.edu.admin.vo.ClassroomVO;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/classroom")
@RequiredArgsConstructor
public class ClassroomController {

    private final ClassroomService classroomService;

    @GetMapping("/page")
    public Result<IPage<ClassroomVO>> getPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String building,
            @RequestParam(required = false) String roomType,
            @RequestParam(required = false) String type) {
        // 兼容前端传递的keyword和roomType参数
        String buildingParam = StringUtils.hasText(keyword) ? keyword : building;
        String typeParam = StringUtils.hasText(roomType) ? roomType : type;
        return Result.success(classroomService.getPage(page, size, buildingParam, typeParam));
    }

    @GetMapping("/list")
    public Result<java.util.List<ClassroomVO>> getList() {
        return Result.success(classroomService.getList());
    }

    @GetMapping("/{id}")
    public Result<ClassroomVO> getById(@PathVariable String id) {
        return Result.success(classroomService.getById(id));
    }

    @PostMapping
    public Result<Void> add(@RequestBody ClassroomDTO dto) {
        classroomService.add(dto);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody ClassroomDTO dto) {
        classroomService.update(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        classroomService.delete(id);
        return Result.success();
    }
}
