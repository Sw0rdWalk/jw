package com.edu.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.common.result.Result;
import com.edu.admin.dto.MajorDTO;
import com.edu.admin.dto.MajorQueryDTO;
import com.edu.admin.service.MajorService;
import com.edu.admin.vo.MajorVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/major")
@RequiredArgsConstructor
public class MajorController {

    private final MajorService majorService;

    @GetMapping("/page")
    public Result<IPage<MajorVO>> getMajorPage(MajorQueryDTO queryDTO) {
        return Result.success(majorService.getMajorPage(queryDTO));
    }

    @GetMapping("/list")
    public Result<List<MajorVO>> getMajorsByCollegeId(@RequestParam(required = false) String collegeId) {
        return Result.success(majorService.getMajorsByCollegeId(collegeId));
    }

    @GetMapping("/{majorId}")
    public Result<MajorVO> getMajorById(@PathVariable String majorId) {
        return Result.success(majorService.getMajorById(majorId));
    }

    @PostMapping
    public Result<Void> addMajor(@RequestBody MajorDTO majorDTO) {
        majorService.addMajor(majorDTO);
        return Result.success();
    }

    @PutMapping
    public Result<Void> updateMajor(@RequestBody MajorDTO majorDTO) {
        majorService.updateMajor(majorDTO);
        return Result.success();
    }

    @DeleteMapping("/{majorId}")
    public Result<Void> deleteMajor(@PathVariable String majorId) {
        majorService.deleteMajor(majorId);
        return Result.success();
    }
}
