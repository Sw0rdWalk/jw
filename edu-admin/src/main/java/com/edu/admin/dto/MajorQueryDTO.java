package com.edu.admin.dto;

import lombok.Data;

@Data
public class MajorQueryDTO {

    private String majorId;

    private String majorName;

    private String collegeId;

    private String keyword;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
