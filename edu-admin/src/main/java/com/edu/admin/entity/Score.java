package com.edu.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("score")
public class Score {
    @TableId(type = IdType.AUTO)
    private Long scoreId;
    private Long selectionId;
    private BigDecimal usualScore;
    private BigDecimal midtermScore;
    private BigDecimal finalScore;
    private BigDecimal totalScore;
    private BigDecimal gpa;
    private Integer usualPercent;
    private Integer midtermPercent;
    private Integer finalPercent;
    private Integer status;
    private String inputBy;
    private LocalDateTime inputTime;
    private LocalDateTime submitTime;
    private LocalDateTime publishTime;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}