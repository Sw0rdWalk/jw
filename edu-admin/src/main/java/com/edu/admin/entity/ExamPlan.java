package com.edu.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("exam_plan")
public class ExamPlan {
    @TableId(type = IdType.AUTO)
    private Long planId;
    private String planName;
    private String semesterId;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
