package com.edu.admin.dto;

import lombok.Data;

@Data
public class ClassInfoDTO {

    private String classId;

    private String className;

    private String majorId;

    private Integer grade;

    private String advisorId;

    private Integer studentCount;
}
