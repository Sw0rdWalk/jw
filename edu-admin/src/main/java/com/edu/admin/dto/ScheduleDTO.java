package com.edu.admin.dto;

import lombok.Data;

@Data
public class ScheduleDTO {
    private Long scheduleId;
    private Long unitId;
    private String roomId;
    private Integer weekday;
    private Integer startSection;
    private Integer endSection;
    private Integer startWeek;
    private Integer endWeek;
    private Integer weekType;
    private String semesterId;
}
