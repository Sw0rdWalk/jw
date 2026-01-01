package com.edu.admin.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CourseDTO {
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
}
