package com.edu.admin.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ClassInfoVO {

    private String classId;

    private String className;

    private String majorId;

    private String majorName;

    private String collegeName;

    private Integer grade;

    private String advisorId;

    private String advisorName;

    private Integer studentCount;

    private LocalDateTime createTime;
}
