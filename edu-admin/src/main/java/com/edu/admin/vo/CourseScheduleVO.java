package com.edu.admin.vo;

import lombok.Data;

/**
 * 课程表VO - 用于展示
 */
@Data
public class CourseScheduleVO {

    private Long id;

    private Long unitId;

    /**
     * 课程名称
     */
    private String courseName;

    /**
     * 课程号
     */
    private String courseId;

    /**
     * 教师姓名
     */
    private String teacherName;

    /**
     * 教师工号
     */
    private String teacherId;

    /**
     * 班级名称（教学班名称）
     */
    private String className;

    /**
     * 星期几(1-7)
     */
    private Integer dayOfWeek;

    /**
     * 星期几文字
     */
    private String dayOfWeekText;

    /**
     * 开始节次
     */
    private Integer startSection;

    /**
     * 结束节次
     */
    private Integer endSection;

    /**
     * 节次文字 如"1-2节"
     */
    private String sectionText;

    /**
     * 教室ID
     */
    private String roomId;

    /**
     * 教室名称
     */
    private String roomName;

    /**
     * 起始周
     */
    private Integer weekStart;

    /**
     * 结束周
     */
    private Integer weekEnd;

    /**
     * 周次文字 如"1-18周"
     */
    private String weekText;

    /**
     * 周类型
     */
    private String weekType;

    /**
     * 学期ID
     */
    private String semesterId;

    /**
     * 学期名称
     */
    private String semesterName;
}
