package com.edu.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.dto.LeaveRequestDTO;
import com.edu.admin.dto.LeaveReviewDTO;
import com.edu.admin.entity.LeaveRequest;

public interface LeaveRequestService {

    /**
     * 提交请假申请
     */
    void submitLeaveRequest(LeaveRequestDTO dto, String applicantId, String applicantType);

    /**
     * 查询我的请假记录
     */
    IPage<LeaveRequest> getMyLeaveRequests(String applicantId, int pageNum, int pageSize);

    /**
     * 管理员查询所有待审核/已审核请假
     */
    IPage<LeaveRequest> getAllLeaveRequests(Integer status, int pageNum, int pageSize);

    /**
     * 审核请假申请
     */
    void reviewLeaveRequest(LeaveReviewDTO dto, String reviewerId);

    /**
     * 撤销请假申请（仅待审核状态可撤销）
     */
    void cancelLeaveRequest(Long id, String applicantId);
}
