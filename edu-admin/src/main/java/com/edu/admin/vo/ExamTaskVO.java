package com.edu.admin.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ExamTaskVO {
    private Long taskId;
    private Long planId;
    private String courseId;
    private String courseName;
    private String examType;
    private Integer duration;
    private BigDecimal totalScore;
    private BigDecimal passScore;
    private Integer status;
}
