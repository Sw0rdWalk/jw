package com.edu.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.admin.dto.LeaveRequestDTO;
import com.edu.admin.dto.LeaveReviewDTO;
import com.edu.admin.entity.LeaveRequest;
import com.edu.admin.entity.Student;
import com.edu.admin.entity.Teacher;
import com.edu.admin.mapper.LeaveRequestMapper;
import com.edu.admin.mapper.StudentMapper;
import com.edu.admin.mapper.TeacherMapper;
import com.edu.admin.service.LeaveRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class LeaveRequestServiceImpl implements LeaveRequestService {

    private final LeaveRequestMapper leaveRequestMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;

    @Override
    public void submitLeaveRequest(LeaveRequestDTO dto, String applicantId, String applicantType) {
        // 根据类型查询申请人姓名
        String applicantName = applicantId;
        if ("STUDENT".equals(applicantType)) {
            Student student = studentMapper.selectById(applicantId);
            if (student != null) {
                applicantName = student.getStuName();
            }
        } else if ("TEACHER".equals(applicantType)) {
            Teacher teacher = teacherMapper.selectById(applicantId);
            if (teacher != null) {
                applicantName = teacher.getTeacherName();
            }
        }
        
        LeaveRequest request = new LeaveRequest();
        request.setApplicantId(applicantId);
        request.setApplicantName(applicantName);
        request.setApplicantType(applicantType);
        request.setLeaveType(dto.getLeaveType());
        request.setStartDate(dto.getStartDate());
        request.setEndDate(dto.getEndDate());
        request.setReason(dto.getReason());
        
        // 计算请假天数
        long days = ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate()) + 1;
        request.setDays((int) days);
        
        request.setStatus(0); // 待审核
        request.setCreateTime(LocalDateTime.now());
        request.setUpdateTime(LocalDateTime.now());
        
        leaveRequestMapper.insert(request);
    }

    @Override
    public IPage<LeaveRequest> getMyLeaveRequests(String applicantId, int pageNum, int pageSize) {
        Page<LeaveRequest> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<LeaveRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LeaveRequest::getApplicantId, applicantId);
        wrapper.orderByDesc(LeaveRequest::getCreateTime);
        return leaveRequestMapper.selectPage(page, wrapper);
    }

    @Override
    public IPage<LeaveRequest> getAllLeaveRequests(Integer status, int pageNum, int pageSize) {
        Page<LeaveRequest> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<LeaveRequest> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(LeaveRequest::getStatus, status);
        }
        wrapper.orderByDesc(LeaveRequest::getCreateTime);
        return leaveRequestMapper.selectPage(page, wrapper);
    }

    @Override
    public void reviewLeaveRequest(LeaveReviewDTO dto, String reviewerId) {
        LeaveRequest request = leaveRequestMapper.selectById(dto.getId());
        if (request == null) {
            throw new RuntimeException("请假申请不存在");
        }
        if (request.getStatus() != 0) {
            throw new RuntimeException("该申请已被审核，无法重复审核");
        }
        
        request.setStatus(dto.getStatus());
        request.setReviewerId(reviewerId);
        request.setReviewComment(dto.getReviewComment());
        request.setReviewTime(LocalDateTime.now());
        request.setUpdateTime(LocalDateTime.now());
        
        leaveRequestMapper.updateById(request);
    }

    @Override
    public void cancelLeaveRequest(Long id, String applicantId) {
        LeaveRequest request = leaveRequestMapper.selectById(id);
        if (request == null) {
            throw new RuntimeException("请假申请不存在");
        }
        if (!request.getApplicantId().equals(applicantId)) {
            throw new RuntimeException("无权撤销他人的申请");
        }
        if (request.getStatus() != 0) {
            throw new RuntimeException("已审核的申请无法撤销");
        }
        
        leaveRequestMapper.deleteById(id);
    }
}
