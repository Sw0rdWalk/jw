package com.edu.admin.controller;

import com.edu.admin.common.result.Result;
import com.edu.admin.common.util.SecurityUtil;
import com.edu.admin.dto.CourseScheduleDTO;
import com.edu.admin.service.CourseScheduleService;
import com.edu.admin.vo.CourseScheduleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedule")
@RequiredArgsConstructor
public class CourseScheduleController {

    private final CourseScheduleService scheduleService;

    /**
     * 添加课表记录（管理员）
     */
    @PostMapping
    public Result<Void> addSchedule(@RequestBody CourseScheduleDTO dto) {
        scheduleService.addSchedule(dto);
        return Result.success();
    }

    /**
     * 更新课表记录（管理员）
     */
    @PutMapping
    public Result<Void> updateSchedule(@RequestBody CourseScheduleDTO dto) {
        scheduleService.updateSchedule(dto);
        return Result.success();
    }

    /**
     * 删除课表记录（管理员）
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteSchedule(@PathVariable Long id) {
        scheduleService.deleteSchedule(id);
        return Result.success();
    }

    /**
     * 学生查询本人课表
     */
    @GetMapping("/student")
    public Result<List<CourseScheduleVO>> getStudentSchedule(@RequestParam String semesterId) {
        String stuId = SecurityUtil.getCurrentUsername();
        List<CourseScheduleVO> list = scheduleService.getStudentSchedule(stuId, semesterId);
        return Result.success(list);
    }

    /**
     * 教师查询本人课表
     */
    @GetMapping("/teacher")
    public Result<List<CourseScheduleVO>> getTeacherSchedule(@RequestParam String semesterId) {
        String teacherId = SecurityUtil.getCurrentUsername();
        List<CourseScheduleVO> list = scheduleService.getTeacherSchedule(teacherId, semesterId);
        return Result.success(list);
    }

    /**
     * 管理员按班级查询课表
     */
    @GetMapping("/class")
    public Result<List<CourseScheduleVO>> getClassSchedule(
            @RequestParam String classId,
            @RequestParam String semesterId) {
        List<CourseScheduleVO> list = scheduleService.getClassSchedule(classId, semesterId);
        return Result.success(list);
    }

    /**
     * 管理员查询所有课表
     */
    @GetMapping("/all")
    public Result<List<CourseScheduleVO>> getAllSchedules(@RequestParam String semesterId) {
        List<CourseScheduleVO> list = scheduleService.getAllSchedules(semesterId);
        return Result.success(list);
    }
}
