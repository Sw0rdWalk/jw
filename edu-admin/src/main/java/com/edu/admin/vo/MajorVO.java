package com.edu.admin.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MajorVO {
    private String majorId;
    private String majorName;
    private String collegeId;
    private String collegeName;
    private Integer educationYear;
    private String degree;
    private LocalDateTime createTime;
}
