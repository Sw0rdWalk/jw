package com.edu.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("course_selection")
public class CourseSelection {
    @TableId(type = IdType.AUTO)
    private Long selectionId;
    private String stuId;
    private Long unitId;
    private String semesterId;
    private LocalDateTime selectionTime;
    private Integer status;
    private LocalDateTime createTime;
}
