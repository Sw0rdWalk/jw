package com.edu.admin.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CollegeVO {

    private String collegeId;

    private String collegeName;

    private String dean;

    private String phone;

    private String description;

    private LocalDateTime createTime;
}
