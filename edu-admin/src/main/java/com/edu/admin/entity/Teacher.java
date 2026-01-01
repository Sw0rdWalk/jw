package com.edu.admin.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("teacher")
public class Teacher {

    @TableId
    private String teacherId;

    private Long userId;

    private String teacherName;

    private String gender;

    private LocalDate birthDate;

    private String collegeId;

    private String title;

    private String education;

    private String phone;

    private String email;

    private String password;

    private String office;

    private String researchArea;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
