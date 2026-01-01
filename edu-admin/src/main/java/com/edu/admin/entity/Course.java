package com.edu.admin.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("course")
public class Course {
    @TableId
    private String courseId;
    private String courseName;
    private BigDecimal credit;
    private Integer hours;
    private Integer theoryHours;
    private Integer practiceHours;
    private String courseType;
    private String examType;
    private String collegeId;
    private String description;
    private String preCourseId;
    private LocalDateTime createTime;
}
