package com.edu.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("exam_invigilator")
public class ExamInvigilator {
    @TableId(type = IdType.AUTO)
    private Long invigilatorId;
    private Long arrangementId;
    private String teacherId;
    private Integer isChief;
}
