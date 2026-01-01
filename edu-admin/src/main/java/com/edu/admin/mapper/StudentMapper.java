package com.edu.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.admin.entity.Student;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StudentMapper extends BaseMapper<Student> {

    @org.apache.ibatis.annotations.Select("SELECT DISTINCT c.course_name FROM course c " +
            "JOIN class_unit cu ON c.course_id = cu.course_id " +
            "JOIN course_selection cs ON cu.unit_id = cs.unit_id " +
            "WHERE cs.stu_id = #{stuId} AND cs.status = 1")
    java.util.List<String> selectCourseNamesByStudentId(String stuId);

    @org.apache.ibatis.annotations.Select("SELECT DISTINCT c.course_id FROM course c " +
            "JOIN class_unit cu ON c.course_id = cu.course_id " +
            "JOIN course_selection cs ON cu.unit_id = cs.unit_id " +
            "WHERE cs.stu_id = #{stuId} AND cs.status = 1")
    java.util.List<String> selectCourseIdsByStudentId(String stuId);

    @org.apache.ibatis.annotations.Delete("DELETE FROM student_course WHERE student_id = #{stuId}")
    void deleteStudentCourses(String stuId);

    @org.apache.ibatis.annotations.Insert("<script>" +
            "INSERT INTO student_course (student_id, course_id) VALUES " +
            "<foreach collection='courseIds' item='item' separator=','>" +
            "(#{stuId}, #{item})" +
            "</foreach>" +
            "</script>")
    void insertStudentCourses(@org.apache.ibatis.annotations.Param("stuId") String stuId, 
                             @org.apache.ibatis.annotations.Param("courseIds") java.util.List<String> courseIds);
}
