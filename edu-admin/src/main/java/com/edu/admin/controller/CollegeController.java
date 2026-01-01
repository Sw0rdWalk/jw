package com.edu.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.common.result.Result;
import com.edu.admin.dto.CollegeDTO;
import com.edu.admin.dto.CollegeQueryDTO;
import com.edu.admin.service.CollegeService;
import com.edu.admin.vo.CollegeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/college")
@RequiredArgsConstructor
public class CollegeController {

    private final CollegeService collegeService;

    @GetMapping("/page")
    public Result<IPage<CollegeVO>> getCollegePage(CollegeQueryDTO queryDTO) {
        return Result.success(collegeService.getCollegePage(queryDTO));
    }

    @GetMapping("/list")
    public Result<List<CollegeVO>> getAllColleges() {
        return Result.success(collegeService.getAllColleges());
    }

    @GetMapping("/{collegeId}")
    public Result<CollegeVO> getCollegeById(@PathVariable String collegeId) {
        return Result.success(collegeService.getCollegeById(collegeId));
    }

    @PostMapping
    public Result<Void> addCollege(@RequestBody CollegeDTO collegeDTO) {
        collegeService.addCollege(collegeDTO);
        return Result.success();
    }

    @PutMapping
    public Result<Void> updateCollege(@RequestBody CollegeDTO collegeDTO) {
        collegeService.updateCollege(collegeDTO);
        return Result.success();
    }

    @DeleteMapping("/{collegeId}")
    public Result<Void> deleteCollege(@PathVariable String collegeId) {
        collegeService.deleteCollege(collegeId);
        return Result.success();
    }
}
