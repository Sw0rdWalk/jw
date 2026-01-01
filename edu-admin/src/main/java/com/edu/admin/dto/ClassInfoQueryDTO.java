package com.edu.admin.dto;

import lombok.Data;

@Data
public class ClassInfoQueryDTO {

    private String classId;

    private String className;

    private String majorId;

    private Integer grade;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
