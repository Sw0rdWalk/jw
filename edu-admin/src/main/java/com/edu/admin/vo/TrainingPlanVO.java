package com.edu.admin.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TrainingPlanVO {
    private Long planId;
    private String majorId;
    private String majorName;
    private String collegeId;
    private String collegeName;
    private Integer grade;
    private String courseId;
    private String courseName;
    private BigDecimal credit;
    private Integer hours;
    private String courseType;
    private Integer semesterNo;
    private String courseCategory;
    private Integer isRequired;
    private BigDecimal minCredit;
    private LocalDateTime createTime;
}
