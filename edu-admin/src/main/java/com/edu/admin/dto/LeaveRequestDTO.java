package com.edu.admin.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 请假申请DTO
 */
@Data
public class LeaveRequestDTO {

    private Long id;

    /**
     * 请假类型：事假/病假/其他
     */
    private String leaveType;

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 结束日期
     */
    private LocalDate endDate;

    /**
     * 请假原因
     */
    private String reason;
}
