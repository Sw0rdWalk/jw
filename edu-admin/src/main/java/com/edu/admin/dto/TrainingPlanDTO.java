package com.edu.admin.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class TrainingPlanDTO {
    private Long planId;
    private String majorId;
    private Integer grade;
    private String courseId;
    private Integer semesterNo;
    private String courseCategory;
    private Integer isRequired;
    private BigDecimal minCredit;
}
