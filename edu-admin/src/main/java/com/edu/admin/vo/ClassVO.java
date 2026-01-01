package com.edu.admin.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ClassVO {
    private String classId;
    private String className;
    private String majorId;
    private String majorName;
    private Integer grade;
    private Integer studentCount;
    private String counselor;
    private LocalDateTime createTime;
}
