package com.edu.admin.dto;

import lombok.Data;

/**
 * 请假审核DTO
 */
@Data
public class LeaveReviewDTO {

    /**
     * 请假申请ID
     */
    private Long id;

    /**
     * 审核结果：1-批准 2-拒绝
     */
    private Integer status;

    /**
     * 审核意见
     */
    private String reviewComment;
}
