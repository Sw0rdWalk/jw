package com.edu.admin.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class StudentDTO {

    private String stuId;

    private String stuName;

    private String gender;

    private LocalDate birthDate;

    private String idCard;

    private String classId;

    private String phone;

    private String email;

    private String address;

    private LocalDate enrollmentDate;

    private LocalDate graduationDate;

    private java.util.List<String> courseIds;

    private Integer status;
}
