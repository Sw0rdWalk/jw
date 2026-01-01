package com.edu.admin.service;

import com.edu.admin.dto.CourseScheduleDTO;
import com.edu.admin.vo.CourseScheduleVO;

import java.util.List;

public interface CourseScheduleService {

    /**
     * 添加课表记录
     */
    void addSchedule(CourseScheduleDTO dto);

    /**
     * 更新课表记录
     */
    void updateSchedule(CourseScheduleDTO dto);

    /**
     * 删除课表记录
     */
    void deleteSchedule(Long id);

    /**
     * 查询学生课表
     */
    List<CourseScheduleVO> getStudentSchedule(String stuId, String semesterId);

    /**
     * 查询教师课表
     */
    List<CourseScheduleVO> getTeacherSchedule(String teacherId, String semesterId);

    /**
     * 按班级查询课表（管理员）
     */
    List<CourseScheduleVO> getClassSchedule(String classId, String semesterId);

    /**
     * 查询所有课表（管理员，分页）
     */
    List<CourseScheduleVO> getAllSchedules(String semesterId);
}
