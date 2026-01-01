package com.edu.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("exam_student")
public class ExamStudent {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long arrangementId;
    private String stuId;
    private Integer seatNumber;
    private String ticketNumber;
    private Integer status;
    private String remark;
}
