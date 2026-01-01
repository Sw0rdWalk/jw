package com.edu.admin.dto;

import lombok.Data;

/**
 * 课程表DTO - 用于添加/修改
 */
@Data
public class CourseScheduleDTO {

    private Long id;

    private String courseId;
    private String teacherId;
    private String classId;

    /**
     * 教学班ID (新版排课关联)
     */
    private Long unitId;



    /**
     * 星期几(1-7)
     */
    private Integer dayOfWeek;

    /**
     * 开始节次(1-12)
     */
    private Integer startSection;

    /**
     * 结束节次(1-12)
     */
    private Integer endSection;

    /**
     * 教室ID
     */
    private String roomId;

    /**
     * 起始周
     */
    private Integer weekStart;

    /**
     * 结束周
     */
    private Integer weekEnd;

    /**
     * 周类型(ALL/ODD/EVEN)
     */
    private String weekType;

    /**
     * 学期ID
     */
    private String semesterId;
}
