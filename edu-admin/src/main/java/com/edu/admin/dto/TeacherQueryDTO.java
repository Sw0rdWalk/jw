package com.edu.admin.dto;

import lombok.Data;

@Data
public class TeacherQueryDTO {

    private String teacherId;

    private String teacherName;

    private String collegeId;

    private String title;

    private String keyword;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
