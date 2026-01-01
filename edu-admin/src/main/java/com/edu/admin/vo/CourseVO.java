package com.edu.admin.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CourseVO {
    private String courseId;
    private String courseName;
    private BigDecimal credit;
    private Integer hours;
    private Integer theoryHours;
    private Integer practiceHours;
    private String courseType;
    private String examType;
    private String collegeId;
    private String collegeName;
    private String description;
    private String preCourseId;
    private String preCourseName;
    private LocalDateTime createTime;
}
