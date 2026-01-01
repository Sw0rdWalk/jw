package com.edu.admin.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class TeacherDTO {

    private String teacherId;

    private String teacherName;

    private String gender;

    private LocalDate birthDate;

    private String collegeId;

    private String title;

    private String education;

    private String phone;

    private String email;

    private String office;

    private String researchArea;
}
