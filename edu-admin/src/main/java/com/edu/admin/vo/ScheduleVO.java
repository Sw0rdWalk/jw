package com.edu.admin.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ScheduleVO {
    private Long scheduleId;
    private Long unitId;
    private String courseName;
    private String teacherName;
    private String roomId;
    private String roomName;
    private Integer weekday;
    private Integer startSection;
    private Integer endSection;
    private Integer startWeek;
    private Integer endWeek;
    private Integer weekType;
    private String semesterId;
    private LocalDateTime createTime;
}
