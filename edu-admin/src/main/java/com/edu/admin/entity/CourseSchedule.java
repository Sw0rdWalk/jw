package com.edu.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程表/时间表实体
 */
@Data
@TableName("course_schedule")
public class CourseSchedule {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联教学班ID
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

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
