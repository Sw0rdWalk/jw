package com.edu.admin.dto;

import lombok.Data;

@Data
public class StudentQueryDTO {

    private String stuId;

    private String stuName;

    private String keyword; // 支持合并搜索学号和姓名

    private String classId;

    private String courseId;

    private String collegeId;

    private Integer status;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
    
    private String teacherId; // 用于教师角色过滤自己课程的学生
}
