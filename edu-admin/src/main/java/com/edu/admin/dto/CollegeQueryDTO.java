package com.edu.admin.dto;

import lombok.Data;

@Data
public class CollegeQueryDTO {

    private String collegeId;

    private String collegeName;

    private String keyword;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
