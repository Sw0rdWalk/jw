package com.edu.admin.dto;

import lombok.Data;

@Data
public class ClassUnitDTO {
    private Long unitId;
    private String courseId;
    private String teacherId;
    private String semesterId;
    private String classId;
    private String className;
    private Integer capacity;
    private Integer targetGrade;
    private String targetMajor;
    private Integer status;
    private String remark;
}
