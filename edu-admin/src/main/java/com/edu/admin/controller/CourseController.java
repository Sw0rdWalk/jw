package com.edu.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.common.result.Result;
import com.edu.admin.dto.CourseDTO;
import com.edu.admin.service.ClassUnitService;
import com.edu.admin.service.CourseService;
import com.edu.admin.vo.ClassUnitVO;
import com.edu.admin.vo.CourseVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/course")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final ClassUnitService classUnitService;

    @GetMapping("/page")
    public Result<IPage<CourseVO>> getPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            String name, String type, String collegeId,
            @RequestParam(required = false) String keyword) {
        
        // 获取当前用户角色和ID
        String currentRole = com.edu.admin.common.util.SecurityUtil.getCurrentUserRole();
        String currentUsername = com.edu.admin.common.util.SecurityUtil.getCurrentUsername();
        String teacherId = null;
        
        if ("TEACHER".equals(currentRole) && currentUsername != null) {
            teacherId = currentUsername; // 教师的username即工号
        }
        
        // 如果传递了keyword，将其作为name进行模糊查询
        if (name == null && keyword != null) {
            name = keyword;
        }
        return Result.success(courseService.getPage(page, size, name, type, collegeId, teacherId));
    }

    @GetMapping("/list")
    public Result<List<CourseVO>> getAllCourses(@RequestParam(required = false) String collegeId) {
        return Result.success(courseService.getAllCourses(collegeId));
    }

    @GetMapping("/available")
    public Result<IPage<ClassUnitVO>> getAvailableCourses(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String semesterId,
            @RequestParam(required = false) String keyword) {
        // 获取当前登录学生ID（如果是学生）
        String currentUsername = com.edu.admin.common.util.SecurityUtil.getCurrentUsername();
        String currentRole = com.edu.admin.common.util.SecurityUtil.getCurrentUserRole();
        String stuId = null;
        if ("STUDENT".equals(currentRole) && currentUsername != null) {
            stuId = currentUsername; // 学生的username就是stuId
        }
        return Result.success(classUnitService.getAvailableCourses(page, size, semesterId, keyword, stuId));
    }

    @GetMapping("/{id}")
    public Result<CourseVO> getById(@PathVariable String id) {
        return Result.success(courseService.getById(id));
    }

    @PostMapping
    public Result<Void> add(@RequestBody CourseDTO dto) {
        courseService.add(dto);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody CourseDTO dto) {
        courseService.update(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        courseService.delete(id);
        return Result.success();
    }
}