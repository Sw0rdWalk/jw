package com.edu.admin.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ScoreVO {
    private Long scoreId;
    private Long selectionId;
    private String stuId;
    private String stuName;
    private String classId;
    private String className;
    private Long unitId;
    private String courseId;
    private String courseName;
    private BigDecimal credit;
    private String teacherName;
    private String semesterId;
    private String semesterName;
    private BigDecimal usualScore;
    private BigDecimal regularScore; // 前端使用的字段名（等于usualScore）
    private BigDecimal midtermScore;
    private BigDecimal finalScore;
    private BigDecimal totalScore;
    private BigDecimal score; // 前端使用的字段名（等于totalScore）
    private BigDecimal gpa;
    private Integer usualPercent;
    private Integer midtermPercent;
    private Integer finalPercent;
    private Integer status;
    private String remark;
    private LocalDateTime updateTime;
}