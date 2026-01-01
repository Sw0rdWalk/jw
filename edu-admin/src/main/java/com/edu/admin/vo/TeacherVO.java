package com.edu.admin.vo;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TeacherVO {

    private String teacherId;

    private Long userId;

    private String teacherName;

    private String gender;

    private LocalDate birthDate;

    private String collegeId;

    private String collegeName;

    private String title;

    private String education;

    private String phone;

    private String email;

    private String office;

    private String researchArea;

    private LocalDateTime createTime;
}
