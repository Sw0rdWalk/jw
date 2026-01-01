package com.edu.admin.dto;

import lombok.Data;

@Data
public class CourseQueryDTO {

    private String courseId;

    private String courseName;

    private String courseType;

    private String collegeId;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}