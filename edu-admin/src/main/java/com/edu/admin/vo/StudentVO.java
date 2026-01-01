package com.edu.admin.vo;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class StudentVO {

    private String stuId;

    private Long userId;

    private String stuName;

    private String gender;

    private LocalDate birthDate;

    private String idCard;

    private String classId;

    private String className;

    private String majorName;

    private String collegeName;

    private String phone;

    private String email;

    private String address;

    private LocalDate enrollmentDate;

    private LocalDate graduationDate;

    private Integer status;

    private java.util.List<String> courseNames;

    private java.util.List<String> courseIds;

    private LocalDateTime createTime;
}
