package com.edu.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("training_plan")
public class TrainingPlan {
    @TableId(type = IdType.AUTO)
    private Long planId;
    private String majorId;
    private Integer grade;
    private String courseId;
    private Integer semesterNo;
    private String courseCategory;
    private Integer isRequired;
    private BigDecimal minCredit;
    private LocalDateTime createTime;
}
