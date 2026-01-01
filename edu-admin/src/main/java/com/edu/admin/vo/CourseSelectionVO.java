package com.edu.admin.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CourseSelectionVO {
    private Long selectionId;
    private String stuId;
    private String stuName;
    private Long unitId;
    private String courseName;
    private String teacherName;
    private String semesterId;
    private String semesterName;
    private LocalDateTime selectionTime;
    private String selectTime; // 格式化后的时间字符串
    private Integer status;
    // 前端需要的字段
    private Integer capacity; // 容量
    private Integer used; // 已选人数
    private Integer remain; // 剩余名额
}
