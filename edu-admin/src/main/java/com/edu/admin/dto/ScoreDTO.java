package com.edu.admin.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ScoreDTO {
    private Long scoreId;
    private Long selectionId;
    // 前端可能传递这些字段来查找selectionId
    private String stuId;
    private String courseId;
    private String semesterId;
    private BigDecimal usualScore;
    private BigDecimal regularScore; // 前端使用的字段名（等于usualScore）
    private BigDecimal midtermScore;
    private BigDecimal finalScore;
    private BigDecimal score; // 前端使用的字段名（等于totalScore或finalScore）
    private Integer usualPercent;
    private Integer midtermPercent;
    private Integer finalPercent;
    private String remark;
}