package com.edu.admin.service.impl;

import com.edu.admin.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public Map<String, Object> getDashboardStats(String role, String userId) {
        Map<String, Object> stats = new HashMap<>();
        
        switch (role) {
            case "ADMIN":
                stats.putAll(getAdminStats());
                break;
            case "TEACHER":
                stats.putAll(getTeacherStats(userId));
                break;
            case "STUDENT":
                stats.putAll(getStudentStats(userId));
                break;
            default:
                break;
        }
        
        return stats;
    }
    
    /**
     * 管理员统计：全校学生数、教师数、课程数、学院数
     */
    private Map<String, Object> getAdminStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 全校学生数
        Integer studentCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM student WHERE status = 1", Integer.class);
        stats.put("studentCount", studentCount != null ? studentCount : 0);
        
        // 在职教师数
        Integer teacherCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM teacher", Integer.class);
        stats.put("teacherCount", teacherCount != null ? teacherCount : 0);
        
        // 开课总数
        Integer courseCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM course", Integer.class);
        stats.put("courseCount", courseCount != null ? courseCount : 0);
        
        // 活跃学院数
        Integer collegeCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM college", Integer.class);
        stats.put("collegeCount", collegeCount != null ? collegeCount : 0);
        
        return stats;
    }
    
    /**
     * 教师统计：授课班级数、授课学生数、本周课时、成绩录入进度
     */
    private Map<String, Object> getTeacherStats(String teacherId) {
        Map<String, Object> stats = new HashMap<>();
        
        // 授课班级数（教学班数量）
        Integer classUnitCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM class_unit WHERE teacher_id = ?", 
            Integer.class, teacherId);
        stats.put("classUnitCount", classUnitCount != null ? classUnitCount : 0);
        
        // 授课学生数（通过 student_course 关联）
        Integer studentCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(DISTINCT sc.student_id) FROM student_course sc " +
            "JOIN teacher_course tc ON sc.course_id = tc.course_id " +
            "WHERE tc.teacher_id = ?", 
            Integer.class, teacherId);
        stats.put("studentCount", studentCount != null ? studentCount : 0);
        
        // 本周课时（简化：统计教学班数 * 2）
        stats.put("weeklyHours", (classUnitCount != null ? classUnitCount : 0) * 2);
        
        // 成绩录入进度
        Integer totalSelections = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM course_selection cs " +
            "JOIN class_unit cu ON cs.unit_id = cu.unit_id " +
            "WHERE cu.teacher_id = ? AND cs.status = 0",
            Integer.class, teacherId);
        
        Integer scoredSelections = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM score s " +
            "JOIN course_selection cs ON s.selection_id = cs.selection_id " +
            "JOIN class_unit cu ON cs.unit_id = cu.unit_id " +
            "WHERE cu.teacher_id = ? AND s.total_score IS NOT NULL",
            Integer.class, teacherId);
        
        int total = totalSelections != null ? totalSelections : 0;
        int scored = scoredSelections != null ? scoredSelections : 0;
        int progress = total > 0 ? (scored * 100 / total) : 0;
        stats.put("scoreProgress", progress);
        
        return stats;
    }
    
    /**
     * 学生统计：已选课程数、当前学分、平均绩点、待考科目
     */
    private Map<String, Object> getStudentStats(String stuId) {
        Map<String, Object> stats = new HashMap<>();
        
        // 已选课程数（通过 student_course）
        Integer courseCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM student_course WHERE student_id = ?", 
            Integer.class, stuId);
        stats.put("courseCount", courseCount != null ? courseCount : 0);
        
        // 当前学分（已修课程的学分总和）
        Double totalCredits = jdbcTemplate.queryForObject(
            "SELECT COALESCE(SUM(c.credit), 0) FROM course c " +
            "JOIN student_course sc ON c.course_id = sc.course_id " +
            "WHERE sc.student_id = ?",
            Double.class, stuId);
        stats.put("totalCredits", totalCredits != null ? totalCredits : 0.0);
        
        // 平均绩点
        Double avgGpa = jdbcTemplate.queryForObject(
            "SELECT COALESCE(AVG(s.gpa), 0) FROM score s " +
            "JOIN course_selection cs ON s.selection_id = cs.selection_id " +
            "WHERE cs.stu_id = ? AND s.gpa IS NOT NULL",
            Double.class, stuId);
        stats.put("averageGpa", avgGpa != null ? Math.round(avgGpa * 100.0) / 100.0 : 0.0);
        
        // 待考科目（已选但未出成绩的课程）
        Integer pendingExams = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM course_selection cs " +
            "LEFT JOIN score s ON cs.selection_id = s.selection_id " +
            "WHERE cs.stu_id = ? AND cs.status = 0 AND s.score_id IS NULL",
            Integer.class, stuId);
        stats.put("pendingExams", pendingExams != null ? pendingExams : 0);
        
        return stats;
    }
}
