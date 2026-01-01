package com.edu.admin.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("student")
public class Student {

    @TableId
    private String stuId;

    private Long userId;

    private String stuName;

    private String gender;

    private LocalDate birthDate;

    private String idCard;

    private String classId;

    private String phone;

    private String email;

    private String password;

    private String address;

    private LocalDate enrollmentDate;

    private LocalDate graduationDate;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
