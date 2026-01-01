package com.edu.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("class_unit")
public class ClassUnit {
    @TableId(type = IdType.AUTO)
    private Long unitId;
    private String courseId;
    private String teacherId;
    private String semesterId;
    private String classId;
    private String className;
    private Integer capacity;
    private Integer selectedCount;
    private Integer targetGrade;
    private String targetMajor;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
}
