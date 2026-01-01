package com.edu.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.common.result.Result;
import com.edu.admin.dto.CourseSelectionDTO;
import com.edu.admin.service.CourseSelectionService;
import com.edu.admin.vo.CourseSelectionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/selection")
@RequiredArgsConstructor
public class CourseSelectionController {

    private final CourseSelectionService selectionService;

    @GetMapping("/page")
    public Result<IPage<CourseSelectionVO>> getPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            String stuId, 
            String stuKeyword,  // 新增：学生关键字搜索
            String courseKeyword,  // 新增：课程关键字搜索
            String teacherId,  // 新增：教师ID筛选
            Long unitId, 
            String semesterId) {
        // 自动注入教师ID
        if (com.edu.admin.common.util.SecurityUtil.isTeacher()) {
            teacherId = com.edu.admin.common.util.SecurityUtil.getCurrentUsername();
        }
        return Result.success(selectionService.getPage(page, size, stuId, stuKeyword, courseKeyword, teacherId, unitId, semesterId));
    }

    @GetMapping("/student/{stuId}")
    public Result<List<CourseSelectionVO>> getByStudent(
            @PathVariable String stuId,
            @RequestParam(required = false) String semesterId) {
        return Result.success(selectionService.getByStudent(stuId, semesterId));
    }

    @PostMapping
    public Result<Void> select(@RequestBody CourseSelectionDTO dto) {
        // 如果是学生选课，自动从JWT获取stuId
        String currentRole = com.edu.admin.common.util.SecurityUtil.getCurrentUserRole();
        if ("STUDENT".equals(currentRole)) {
            String currentUsername = com.edu.admin.common.util.SecurityUtil.getCurrentUsername();
            if (currentUsername != null) {
                dto.setStuId(currentUsername);
            }
        }
        selectionService.select(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> drop(@PathVariable Long id) {
        selectionService.drop(id);
        return Result.success();
    }
}