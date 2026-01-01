package com.edu.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.common.result.Result;
import com.edu.admin.dto.TeacherDTO;
import com.edu.admin.dto.TeacherQueryDTO;
import com.edu.admin.service.TeacherService;
import com.edu.admin.vo.TeacherVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;

    @GetMapping("/page")
    public Result<IPage<TeacherVO>> getTeacherPage(TeacherQueryDTO queryDTO) {
        return Result.success(teacherService.getTeacherPage(queryDTO));
    }

    @GetMapping("/list")
    public Result<java.util.List<TeacherVO>> getTeacherList(
            @RequestParam(required = false) String collegeId,
            @RequestParam(required = false) String courseId) {
        return Result.success(teacherService.getList(collegeId, courseId));
    }

    @GetMapping("/{teacherId}")
    public Result<TeacherVO> getTeacherById(@PathVariable String teacherId) {
        return Result.success(teacherService.getTeacherById(teacherId));
    }

    @PostMapping
    public Result<Void> addTeacher(@RequestBody TeacherDTO teacherDTO) {
        teacherService.addTeacher(teacherDTO);
        return Result.success();
    }

    @PutMapping
    public Result<Void> updateTeacher(@RequestBody TeacherDTO teacherDTO) {
        teacherService.updateTeacher(teacherDTO);
        return Result.success();
    }

    @DeleteMapping("/{teacherId}")
    public Result<Void> deleteTeacher(@PathVariable String teacherId) {
        teacherService.deleteTeacher(teacherId);
        return Result.success();
    }
}
