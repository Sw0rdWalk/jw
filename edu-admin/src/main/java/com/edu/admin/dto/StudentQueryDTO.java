package com.edu.admin.dto;

import lombok.Data;

@Data
public class StudentQueryDTO {

    private String stuId;

    private String stuName;

    private String keyword; // 支持合并搜索学号和姓名

    private String classId;

    private Integer status;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
