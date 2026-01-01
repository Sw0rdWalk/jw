package com.edu.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.admin.entity.CourseSchedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CourseScheduleMapper extends BaseMapper<CourseSchedule> {

    /**
     * 检查时间/教室冲突
     * 查询同学期、同星期、同教室、节次有重叠的记录
     */
    @Select("<script>" +
            "SELECT * FROM course_schedule " +
            "WHERE semester_id = #{semesterId} " +
            "AND day_of_week = #{dayOfWeek} " +
            "AND room_id = #{roomId} " +
            "AND NOT (end_section &lt; #{startSection} OR start_section &gt; #{endSection}) " +
            "<if test='excludeId != null'> AND id != #{excludeId} </if>" +
            "AND (" +
            "  (week_type = 'ALL') OR " +
            "  (#{weekType} = 'ALL') OR " +
            "  (week_type = #{weekType}) " +
            ") " +
            "AND NOT (week_end &lt; #{weekStart} OR week_start &gt; #{weekEnd}) " +
            "</script>")
    List<CourseSchedule> findConflicts(
            @Param("semesterId") String semesterId,
            @Param("dayOfWeek") Integer dayOfWeek,
            @Param("roomId") String roomId,
            @Param("startSection") Integer startSection,
            @Param("endSection") Integer endSection,
            @Param("weekStart") Integer weekStart,
            @Param("weekEnd") Integer weekEnd,
            @Param("weekType") String weekType,
            @Param("excludeId") Long excludeId
    );

    /**
     * 查询学生课表（通过选课记录）
     */
    @Select("SELECT cs.* FROM course_schedule cs " +
            "JOIN class_unit cu ON cs.unit_id = cu.unit_id " +
            "JOIN course_selection sel ON sel.unit_id = cu.unit_id " +
            "WHERE sel.stu_id = #{stuId} AND cs.semester_id = #{semesterId} AND sel.status = 1 " +
            "ORDER BY cs.day_of_week, cs.start_section")
    List<CourseSchedule> findByStudent(@Param("stuId") String stuId, @Param("semesterId") String semesterId);

    /**
     * 查询教师课表（通过教学班）
     */
    @Select("SELECT cs.* FROM course_schedule cs " +
            "JOIN class_unit cu ON cs.unit_id = cu.unit_id " +
            "WHERE cu.teacher_id = #{teacherId} AND cs.semester_id = #{semesterId} " +
            "ORDER BY cs.day_of_week, cs.start_section")
    List<CourseSchedule> findByTeacher(@Param("teacherId") String teacherId, @Param("semesterId") String semesterId);

    /**
     * 按班级查询课表（用于管理员）
     */
    @Select("SELECT cs.* FROM course_schedule cs " +
            "JOIN class_unit cu ON cs.unit_id = cu.unit_id " +
            "WHERE cu.class_id = #{classId} AND cs.semester_id = #{semesterId} " +
            "ORDER BY cs.day_of_week, cs.start_section")
    List<CourseSchedule> findByClass(@Param("classId") String classId, @Param("semesterId") String semesterId);
}
