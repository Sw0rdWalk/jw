package com.edu.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.common.result.Result;
import com.edu.admin.common.util.SecurityUtil;
import com.edu.admin.entity.ExamPlan;
import com.edu.admin.entity.ExamTask;
import com.edu.admin.entity.ExamRoomArrangement;
import com.edu.admin.entity.ExamInvigilator;
import com.edu.admin.vo.ExamTaskVO;
import com.edu.admin.service.ExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exam")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;

    @GetMapping("/plan/page")
    public Result<IPage<ExamPlan>> getPlanPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            String semesterId) {
        return Result.success(examService.getPlanPage(page, size, semesterId));
    }

    @PostMapping("/plan")
    public Result<Void> addPlan(@RequestBody ExamPlan plan) {
        examService.addPlan(plan);
        return Result.success();
    }

    @PutMapping("/plan")
    public Result<Void> updatePlan(@RequestBody ExamPlan plan) {
        examService.updatePlan(plan);
        return Result.success();
    }

    @DeleteMapping("/plan/{id}")
    public Result<Void> deletePlan(@PathVariable Long id) {
        examService.deletePlan(id);
        return Result.success();
    }

    @PostMapping("/task/init/{planId}")
    public Result<Void> initTasks(@PathVariable Long planId) {
        examService.initTasksFromSemester(planId);
        return Result.success();
    }

    @GetMapping("/task/list/{planId}")
    public Result<List<ExamTaskVO>> getTasksByPlan(@PathVariable Long planId) {
        return Result.success(examService.getTasksByPlan(planId));
    }

    @PutMapping("/task")
    public Result<Void> updateTask(@RequestBody ExamTask task) {
        examService.updateTask(task);
        return Result.success();
    }

    @GetMapping("/arrangement/list/{taskId}")
    public Result<List<ExamRoomArrangement>> getArrangements(@PathVariable Long taskId) {
        return Result.success(examService.getArrangements(taskId));
    }

    @PostMapping("/arrangement")
    public Result<Void> addArrangement(@RequestBody ExamRoomArrangement arrangement) {
        examService.addArrangement(arrangement);
        return Result.success();
    }

    @DeleteMapping("/arrangement/{id}")
    public Result<Void> deleteArrangement(@PathVariable Long id) {
        examService.deleteArrangement(id);
        return Result.success();
    }

    @PostMapping("/student/distribute/{taskId}")
    public Result<Void> distributeStudents(@PathVariable Long taskId) {
        examService.distributeStudents(taskId);
        return Result.success();
    }

    @GetMapping("/my")
    public Result<List<Map<String, Object>>> getMyExams() {
        String role = SecurityUtil.getCurrentUserRole();
        String id = SecurityUtil.getCurrentUsername();
        if ("STUDENT".equals(role)) {
            return Result.success(examService.getStudentExams(id));
        } else if ("TEACHER".equals(role)) {
            return Result.success(examService.getTeacherInvigilations(id));
        }
        return Result.success();
    }

    // 监考管理相关
    @GetMapping("/invigilator/list/{arrangementId}")
    public Result<List<ExamInvigilator>> getInvigilators(@PathVariable Long arrangementId) {
        return Result.success(examService.getInvigilators(arrangementId));
    }

    @PostMapping("/invigilator")
    public Result<Void> addInvigilator(@RequestBody ExamInvigilator invigilator) {
        examService.addInvigilator(invigilator);
        return Result.success();
    }

    @DeleteMapping("/invigilator/{id}")
    public Result<Void> deleteInvigilator(@PathVariable Long id) {
        examService.deleteInvigilator(id);
        return Result.success();
    }
}
