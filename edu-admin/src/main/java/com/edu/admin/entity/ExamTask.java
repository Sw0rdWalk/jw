package com.edu.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("exam_task")
public class ExamTask {
    @TableId(type = IdType.AUTO)
    private Long taskId;
    private Long planId;
    private String courseId;
    private String examType;
    private Integer duration;
    private BigDecimal totalScore;
    private BigDecimal passScore;
    private Integer status;
}
