package com.edu.admin.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ClassUnitVO {
    private Long unitId;
    private String courseId;
    private String courseName;
    private String teacherId;
    private String teacherName;
    private String semesterId;
    private String semesterName;
    private String classId;
    private String className;
    private Integer capacity;
    private Integer selectedCount;
    // 前端需要的字段
    private Integer used; // 已选人数（等于selectedCount）
    private Integer remain; // 剩余名额
    private Boolean isPicked; // 是否已选（用于学生视图）
    private Integer targetGrade;
    private String targetMajor;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
}
