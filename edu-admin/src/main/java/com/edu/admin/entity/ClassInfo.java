package com.edu.admin.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("class_info")
public class ClassInfo {
    @TableId
    private String classId;
    private String className;
    private String majorId;
    private Integer grade;
    private Integer studentCount;
    private String counselor;
    private LocalDateTime createTime;
}
