package com.edu.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.entity.ExamPlan;
import com.edu.admin.entity.ExamTask;
import com.edu.admin.entity.ExamRoomArrangement;
import com.edu.admin.entity.ExamInvigilator;
import com.edu.admin.vo.ExamTaskVO;
import java.util.List;
import java.util.Map;

public interface ExamService {
    // 考试计划管理
    IPage<ExamPlan> getPlanPage(int page, int size, String semesterId);
    void addPlan(ExamPlan plan);
    void updatePlan(ExamPlan plan);
    void deletePlan(Long planId);

    // 考试任务与排考
    void initTasksFromSemester(Long planId);
    List<ExamTaskVO> getTasksByPlan(Long planId);
    void updateTask(ExamTask task);
    
    // 排考编排
    void autoArrange(Long planId); // 自动排考原型
    List<ExamRoomArrangement> getArrangements(Long taskId);
    void addArrangement(ExamRoomArrangement arrangement);
    void deleteArrangement(Long arrangementId);
    
    // 学生分配
    void distributeStudents(Long taskId);
    
    // 教师监考查询
    List<Map<String, Object>> getTeacherInvigilations(String teacherId);
    
    // 学生考试日程查询
    List<Map<String, Object>> getStudentExams(String stuId);
    
    // 监考人员管理
    List<ExamInvigilator> getInvigilators(Long arrangementId);
    void addInvigilator(ExamInvigilator invigilator);
    void deleteInvigilator(Long invigilatorId);
}
