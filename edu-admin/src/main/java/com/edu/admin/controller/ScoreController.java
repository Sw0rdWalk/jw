package com.edu.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.common.result.Result;
import com.edu.admin.dto.ScoreDTO;
import com.edu.admin.service.ScoreService;
import com.edu.admin.vo.ScoreVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/score")
@RequiredArgsConstructor
public class ScoreController {

    private final ScoreService scoreService;

    @GetMapping("/page")
    public Result<IPage<ScoreVO>> getPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String stuKeyword,
            @RequestParam(required = false) String courseKeyword,
            @RequestParam(required = false) String semesterId) {
        return Result.success(scoreService.getPage(page, size, stuKeyword, courseKeyword, semesterId));
    }

    @GetMapping("/teacher/page")
    public Result<IPage<ScoreVO>> getTeacherPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            String semesterId, String courseKeyword) {
        return Result.success(scoreService.getTeacherPage(page, size, semesterId, courseKeyword));
    }

    @GetMapping("/teacher/courses")
    public Result<List<Map<String, Object>>> getTeacherCourses(String semesterId) {
        return Result.success(scoreService.getTeacherCourseStatus(semesterId));
    }

    @GetMapping("/my")
    public Result<IPage<ScoreVO>> getMyScore(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            String semesterId) {
        return Result.success(scoreService.getMyScore(page, size, semesterId));
    }

    @GetMapping("/student/{stuId}")
    public Result<List<ScoreVO>> getByStudent(
            @PathVariable String stuId,
            @RequestParam(required = false) String semesterId) {
        return Result.success(scoreService.getByStudent(stuId, semesterId));
    }

    @GetMapping("/unit/{unitId}")
    public Result<List<ScoreVO>> getByUnit(@PathVariable Long unitId) {
        return Result.success(scoreService.getByUnit(unitId));
    }

    @GetMapping("/{id}")
    public Result<ScoreVO> getById(@PathVariable Long id) {
        return Result.success(scoreService.getById(id));
    }

    @GetMapping("/statistics/{stuId}")
    public Result<Map<String, Object>> getStudentStatistics(@PathVariable String stuId) {
        return Result.success(scoreService.getStudentStatistics(stuId));
    }

    @PostMapping
    public Result<Void> add(@RequestBody ScoreDTO dto) {
        // 如果前端传递了stuId、courseId、semesterId但没有selectionId，需要查找
        if (dto.getSelectionId() == null && dto.getStuId() != null && dto.getCourseId() != null) {
            // 通过stuId、courseId、semesterId查找选课记录
            Long selectionId = scoreService.findSelectionId(dto.getStuId(), dto.getCourseId(), dto.getSemesterId());
            if (selectionId == null) {
                throw new RuntimeException("未找到对应的选课记录，请先选课");
            }
            dto.setSelectionId(selectionId);
        }
        scoreService.add(dto);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody ScoreDTO dto) {
        // 如果前端只传递了score（总成绩），需要特殊处理
        // 这种情况通常是从简化界面录入，只录入总成绩
        if (dto.getScore() != null && dto.getFinalScore() == null && dto.getUsualScore() == null) {
            // 只录入总成绩的情况，设置到finalScore，并设置比例为100%
            dto.setFinalScore(dto.getScore());
            dto.setUsualPercent(0);
            dto.setMidtermPercent(0);
            dto.setFinalPercent(100);
        }
        scoreService.update(dto);
        return Result.success();
    }

    @PostMapping("/batch")
    public Result<Void> batchAdd(@RequestBody List<ScoreDTO> dtoList) {
        scoreService.batchAdd(dtoList);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        scoreService.delete(id);
        return Result.success();
    }
}