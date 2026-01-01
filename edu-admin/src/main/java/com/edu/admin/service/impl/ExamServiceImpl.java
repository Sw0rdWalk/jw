package com.edu.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.admin.entity.*;
import com.edu.admin.mapper.*;
import com.edu.admin.service.ExamService;
import com.edu.admin.vo.ExamTaskVO;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamServiceImpl implements ExamService {

    private final ExamPlanMapper examPlanMapper;
    private final ExamTaskMapper examTaskMapper;
    private final ExamRoomArrangementMapper arrangementMapper;
    private final ExamInvigilatorMapper invigilatorMapper;
    private final ExamStudentMapper examStudentMapper;
    private final ClassUnitMapper classUnitMapper;
    private final CourseMapper courseMapper;
    private final CourseSelectionMapper courseSelectionMapper;
    private final StudentMapper studentMapper;
    private final ClassInfoMapper classInfoMapper;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public IPage<ExamPlan> getPlanPage(int page, int size, String semesterId) {
        LambdaQueryWrapper<ExamPlan> wrapper = new LambdaQueryWrapper<>();
        if (semesterId != null && !semesterId.isEmpty()) {
            wrapper.eq(ExamPlan::getSemesterId, semesterId);
        }
        wrapper.orderByDesc(ExamPlan::getStartDate);
        return examPlanMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public void addPlan(ExamPlan plan) {
        examPlanMapper.insert(plan);
    }

    @Override
    public void updatePlan(ExamPlan plan) {
        examPlanMapper.updateById(plan);
    }

    @Override
    public void deletePlan(Long planId) {
        //级联删除逻辑以后再做，暂时先做基础删除
        examPlanMapper.deleteById(planId);
    }

    @Override
    @Transactional
    public void initTasksFromSemester(Long planId) {
        ExamPlan plan = examPlanMapper.selectById(planId);
        if (plan == null) return;

        // 获取该学地所有正在开设的教学班所对应的唯一课程
        LambdaQueryWrapper<ClassUnit> unitWrapper = new LambdaQueryWrapper<>();
        unitWrapper.eq(ClassUnit::getSemesterId, plan.getSemesterId());
        unitWrapper.eq(ClassUnit::getStatus, 1);
        List<ClassUnit> units = classUnitMapper.selectList(unitWrapper);

        List<String> courseIds = units.stream()
                .map(ClassUnit::getCourseId)
                .distinct()
                .collect(Collectors.toList());

        for (String courseId : courseIds) {
            // 检查是否已经存在
            LambdaQueryWrapper<ExamTask> taskWrapper = new LambdaQueryWrapper<>();
            taskWrapper.eq(ExamTask::getPlanId, planId).eq(ExamTask::getCourseId, courseId);
            if (examTaskMapper.selectCount(taskWrapper) == 0) {
                ExamTask task = new ExamTask();
                task.setPlanId(planId);
                task.setCourseId(courseId);
                task.setExamType("闭卷");
                task.setDuration(120);
                task.setStatus(1); // 待安排
                examTaskMapper.insert(task);
            }
        }
    }

    @Override
    public List<ExamTaskVO> getTasksByPlan(Long planId) {
        List<ExamTask> tasks = examTaskMapper.selectList(new LambdaQueryWrapper<ExamTask>().eq(ExamTask::getPlanId, planId));
        return tasks.stream().map(t -> {
            ExamTaskVO vo = new ExamTaskVO();
            vo.setTaskId(t.getTaskId());
            vo.setPlanId(t.getPlanId());
            vo.setCourseId(t.getCourseId());
            vo.setExamType(t.getExamType());
            vo.setDuration(t.getDuration());
            vo.setTotalScore(t.getTotalScore());
            vo.setPassScore(t.getPassScore());
            vo.setStatus(t.getStatus());
            
            Course course = courseMapper.selectById(t.getCourseId());
            if (course != null) {
                vo.setCourseName(course.getCourseName());
            }
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public void updateTask(ExamTask task) {
        examTaskMapper.updateById(task);
    }

    @Override
    public void autoArrange(Long planId) {
        // 这是后续的高级功能，目前先留空
    }

    @Override
    public List<ExamRoomArrangement> getArrangements(Long taskId) {
        return arrangementMapper.selectList(new LambdaQueryWrapper<ExamRoomArrangement>().eq(ExamRoomArrangement::getTaskId, taskId));
    }

    @Override
    @Transactional
    public void addArrangement(ExamRoomArrangement arrangement) {
        arrangementMapper.insert(arrangement);
        // 更新任务状态为已编排 (2)
        ExamTask task = new ExamTask();
        task.setTaskId(arrangement.getTaskId());
        task.setStatus(2);
        examTaskMapper.updateById(task);
    }

    @Override
    @Transactional
    public void deleteArrangement(Long arrangementId) {
        ExamRoomArrangement target = arrangementMapper.selectById(arrangementId);
        if (target != null) {
            Long taskId = target.getTaskId();
            arrangementMapper.deleteById(arrangementId);
            
            // 如果该任务没有其他编排了，恢复状态为待安排 (1)
            LambdaQueryWrapper<ExamRoomArrangement> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ExamRoomArrangement::getTaskId, taskId);
            if (arrangementMapper.selectCount(wrapper) == 0) {
                ExamTask task = new ExamTask();
                task.setTaskId(taskId);
                task.setStatus(1);
                examTaskMapper.updateById(task);
            }
        }
    }

    @Override
    @Transactional
    public void distributeStudents(Long taskId) {
        ExamTask task = examTaskMapper.selectById(taskId);
        if (task == null) return;
        ExamPlan plan = examPlanMapper.selectById(task.getPlanId());
        if (plan == null) return;

        // 1. 获取选课学生
        String stuSql = "SELECT DISTINCT sel.stu_id FROM course_selection sel " +
                        "JOIN class_unit cu ON sel.unit_id = cu.unit_id " +
                        "WHERE cu.semester_id = ? AND cu.course_id = ? AND sel.status = 1";
        List<String> studentIds = jdbcTemplate.queryForList(stuSql, String.class, plan.getSemesterId(), task.getCourseId());
        
        if (studentIds.isEmpty()) return;

        // 2. 获取考场安排
        List<ExamRoomArrangement> arrangements = arrangementMapper.selectList(
                new LambdaQueryWrapper<ExamRoomArrangement>().eq(ExamRoomArrangement::getTaskId, taskId)
                        .orderByAsc(ExamRoomArrangement::getArrangementId)
        );

        if (arrangements.isEmpty()) return;

        // 3. 清除旧分配
        for (ExamRoomArrangement arr : arrangements) {
            examStudentMapper.delete(new LambdaQueryWrapper<ExamStudent>().eq(ExamStudent::getArrangementId, arr.getArrangementId()));
            arr.setCurrentCount(0);
        }

        // 4. 按顺序分配学生
        int stuIndex = 0;
        for (ExamRoomArrangement arr : arrangements) {
            int current = 0;
            int roomCapacity = arr.getCapacity();
            
            while (current < roomCapacity && stuIndex < studentIds.size()) {
                saveExamStudent(arr.getArrangementId(), studentIds.get(stuIndex++), ++current, plan.getPlanId());
            }
            
            arr.setCurrentCount(current);
            arrangementMapper.updateById(arr);
            
            if (stuIndex >= studentIds.size()) break;
        }

        if (stuIndex < studentIds.size()) {
            throw new RuntimeException("全部考场容量不足，尚有 " + (studentIds.size() - stuIndex) + " 名学生未分配座次");
        }
    }

    private void saveExamStudent(Long arrangementId, String stuId, int seatNum, Long planId) {
        ExamStudent es = new ExamStudent();
        es.setArrangementId(arrangementId);
        es.setStuId(stuId);
        es.setSeatNumber(seatNum);
        es.setStatus(1);
        es.setTicketNumber("T" + planId + "-" + stuId);
        examStudentMapper.insert(es);
    }

    @Override
    public List<ExamInvigilator> getInvigilators(Long arrangementId) {
        return invigilatorMapper.selectList(new LambdaQueryWrapper<ExamInvigilator>().eq(ExamInvigilator::getArrangementId, arrangementId));
    }

    @Override
    public void addInvigilator(ExamInvigilator invigilator) {
        invigilatorMapper.insert(invigilator);
    }

    @Override
    public void deleteInvigilator(Long invigilatorId) {
        invigilatorMapper.deleteById(invigilatorId);
    }

    @Override
    public List<Map<String, Object>> getTeacherInvigilations(String teacherId) {
        String sql = "SELECT era.arrangement_id as arrangementId, era.task_id as taskId, era.room_id as roomId, " +
                    "DATE_FORMAT(era.exam_date, '%Y-%m-%d') as examDate, " +
                    "TIME_FORMAT(era.start_time, '%H:%i') as startTime, " +
                    "TIME_FORMAT(era.end_time, '%H:%i') as endTime, " +
                    "et.course_id as courseId, c.course_name as courseName, " +
                    "COALESCE(ei.is_chief, 0) as isChief, " +
                    "et.exam_type as examType, ep.plan_name as planName, " +
                    "CASE WHEN ei.teacher_id IS NOT NULL THEN 'INVIGILATOR' ELSE 'LECTURER' END as roleType " +
                    "FROM exam_room_arrangement era " +
                    "JOIN exam_task et ON era.task_id = et.task_id " +
                    "JOIN exam_plan ep ON et.plan_id = ep.plan_id " +
                    "JOIN course c ON et.course_id = c.course_id " +
                    "LEFT JOIN exam_invigilator ei ON era.arrangement_id = ei.arrangement_id AND ei.teacher_id = ? " +
                    "WHERE ep.status >= 1 AND (ei.teacher_id IS NOT NULL OR et.course_id IN " +
                    "(SELECT DISTINCT course_id FROM class_unit WHERE teacher_id = ? AND semester_id = ep.semester_id)) " +
                    "ORDER BY era.exam_date, era.start_time";
        return jdbcTemplate.queryForList(sql, teacherId, teacherId);
    }

    @Override
    public List<Map<String, Object>> getStudentExams(String stuId) {
        String sql = "SELECT era.arrangement_id as arrangementId, era.task_id as taskId, era.room_id as roomId, " +
                    "DATE_FORMAT(era.exam_date, '%Y-%m-%d') as examDate, " +
                    "TIME_FORMAT(era.start_time, '%H:%i') as startTime, " +
                    "TIME_FORMAT(era.end_time, '%H:%i') as endTime, " +
                    "et.course_id as courseId, c.course_name as courseName, et.exam_type as examType, " +
                    "es.seat_number as seatNumber, es.ticket_number as ticketNumber, es.status as studentStatus, " +
                    "ep.plan_name as planName " +
                    "FROM exam_student es " +
                    "JOIN exam_room_arrangement era ON es.arrangement_id = era.arrangement_id " +
                    "JOIN exam_task et ON era.task_id = et.task_id " +
                    "JOIN exam_plan ep ON et.plan_id = ep.plan_id " +
                    "JOIN course c ON et.course_id = c.course_id " +
                    "WHERE es.stu_id = ? AND ep.status >= 1 " +
                    "ORDER BY era.exam_date, era.start_time";
        return jdbcTemplate.queryForList(sql, stuId);
    }
}
