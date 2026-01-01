package com.edu.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.common.result.Result;
import com.edu.admin.common.util.SecurityUtil;
import com.edu.admin.dto.LeaveRequestDTO;
import com.edu.admin.dto.LeaveReviewDTO;
import com.edu.admin.entity.LeaveRequest;
import com.edu.admin.service.LeaveRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/leave")
@RequiredArgsConstructor
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;

    /**
     * 提交请假申请（学生/教师）
     */
    @PostMapping
    public Result<Void> submitLeaveRequest(@RequestBody LeaveRequestDTO dto) {
        String applicantId = SecurityUtil.getCurrentUsername();
        String role = SecurityUtil.getCurrentUserRole();
        String applicantType = "ADMIN".equals(role) ? "ADMIN" : role;
        
        // 申请人姓名将在Service层根据ID查询
        leaveRequestService.submitLeaveRequest(dto, applicantId, applicantType);
        return Result.success();
    }

    /**
     * 查询我的请假记录（学生/教师）
     */
    @GetMapping("/my")
    public Result<IPage<LeaveRequest>> getMyLeaveRequests(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        String applicantId = SecurityUtil.getCurrentUsername();
        IPage<LeaveRequest> page = leaveRequestService.getMyLeaveRequests(applicantId, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 管理员查询所有请假申请
     */
    @GetMapping("/all")
    public Result<IPage<LeaveRequest>> getAllLeaveRequests(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        IPage<LeaveRequest> page = leaveRequestService.getAllLeaveRequests(status, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 审核请假申请（管理员）
     */
    @PutMapping("/review")
    public Result<Void> reviewLeaveRequest(@RequestBody LeaveReviewDTO dto) {
        String reviewerId = SecurityUtil.getCurrentUsername();
        leaveRequestService.reviewLeaveRequest(dto, reviewerId);
        return Result.success();
    }

    /**
     * 撤销请假申请（本人）
     */
    @DeleteMapping("/{id}")
    public Result<Void> cancelLeaveRequest(@PathVariable Long id) {
        String applicantId = SecurityUtil.getCurrentUsername();
        leaveRequestService.cancelLeaveRequest(id, applicantId);
        return Result.success();
    }
}
