package com.edu.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.admin.dto.ScoreDTO;
import com.edu.admin.common.util.SecurityUtil;
import com.edu.admin.entity.*;
import com.edu.admin.mapper.*;
import com.edu.admin.service.ScoreService;
import com.edu.admin.vo.ScoreVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScoreServiceImpl implements ScoreService {

    private final ScoreMapper scoreMapper;
    private final CourseSelectionMapper selectionMapper;
    private final StudentMapper studentMapper;
    private final ClassUnitMapper classUnitMapper;
    private final CourseMapper courseMapper;
    private final TeacherMapper teacherMapper;
    private final ClassInfoMapper classInfoMapper;
    private final SemesterMapper semesterMapper;
    private final ExamPlanMapper examPlanMapper;
    private final ExamTaskMapper examTaskMapper;
    private final ExamRoomArrangementMapper arrangementMapper;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public IPage<ScoreVO> getPage(int page, int size, String stuKeyword, String courseKeyword, String semesterId) {
        LambdaQueryWrapper<CourseSelection> selWrapper = new LambdaQueryWrapper<>();
        
        // 根据学期筛选
        if (StringUtils.hasText(semesterId)) {
            selWrapper.eq(CourseSelection::getSemesterId, semesterId);
        }
        selWrapper.eq(CourseSelection::getStatus, 1);
        
        // 根据学生关键字筛选
        if (StringUtils.hasText(stuKeyword)) {
            LambdaQueryWrapper<Student> stuWrapper = new LambdaQueryWrapper<>();
            stuWrapper.and(w -> w.like(Student::getStuId, stuKeyword).or().like(Student::getStuName, stuKeyword));
            List<Student> students = studentMapper.selectList(stuWrapper);
            if (students.isEmpty()) {
                return new Page<>(page, size);
            }
            List<String> stuIds = students.stream().map(Student::getStuId).collect(Collectors.toList());
            selWrapper.in(CourseSelection::getStuId, stuIds);
        }
        
        // 根据课程关键字筛选
        if (StringUtils.hasText(courseKeyword)) {
            LambdaQueryWrapper<Course> courseWrapper = new LambdaQueryWrapper<>();
            courseWrapper.and(w -> w.like(Course::getCourseName, courseKeyword)
                    .or().like(Course::getCourseId, courseKeyword));
            List<Course> courses = courseMapper.selectList(courseWrapper);
            if (courses.isEmpty()) {
                return new Page<>(page, size);
            }
            List<String> courseIds = courses.stream().map(Course::getCourseId).collect(Collectors.toList());
            
            LambdaQueryWrapper<ClassUnit> unitWrapper = new LambdaQueryWrapper<>();
            unitWrapper.in(ClassUnit::getCourseId, courseIds);
            List<Long> unitIds = classUnitMapper.selectList(unitWrapper).stream()
                    .map(ClassUnit::getUnitId)
                    .collect(Collectors.toList());
            if (!unitIds.isEmpty()) {
                selWrapper.in(CourseSelection::getUnitId, unitIds);
            } else {
                return new Page<>();
            }
        }

        List<CourseSelection> selections = selectionMapper.selectList(selWrapper);
        if (selections.isEmpty()) {
            return new Page<>();
        }

        List<Long> selectionIds = selections.stream()
                .map(CourseSelection::getSelectionId)
                .collect(Collectors.toList());

        Page<Score> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Score::getSelectionId, selectionIds);
        wrapper.orderByDesc(Score::getUpdateTime);

        IPage<Score> result = scoreMapper.selectPage(pageObj, wrapper);
        return result.convert(this::toVO);
    }

    @Override
    public IPage<ScoreVO> getTeacherPage(int page, int size, String semesterId, String courseKeyword) {
        // 获取当前登录教师
        String currentUsername = SecurityUtil.getCurrentUsername();
        if (currentUsername == null) {
            throw new RuntimeException("未登录");
        }
        
        Teacher teacher = teacherMapper.selectOne(new LambdaQueryWrapper<Teacher>()
                .eq(Teacher::getTeacherId, currentUsername));
        if (teacher == null) {
            throw new RuntimeException("教师信息不存在");
        }

        // 查询该教师在 teacher_course 中关联的所有课程的教学班
        LambdaQueryWrapper<ClassUnit> unitWrapper = new LambdaQueryWrapper<>();
        unitWrapper.inSql(ClassUnit::getCourseId, "select course_id from teacher_course where teacher_id = '" + teacher.getTeacherId() + "'");
        if (StringUtils.hasText(semesterId)) {
            unitWrapper.eq(ClassUnit::getSemesterId, semesterId);
        }
        List<Long> unitIds = classUnitMapper.selectList(unitWrapper).stream()
                .map(ClassUnit::getUnitId)
                .collect(Collectors.toList());

        if (unitIds.isEmpty()) {
            return new Page<>();
        }

        // 如果指定了课程关键字，查找符合的课程ID
        if (StringUtils.hasText(courseKeyword)) {
            LambdaQueryWrapper<Course> courseWrapper = new LambdaQueryWrapper<>();
            courseWrapper.and(w -> w.like(Course::getCourseName, courseKeyword)
                    .or().like(Course::getCourseId, courseKeyword));
            List<String> courseIds = courseMapper.selectList(courseWrapper).stream()
                    .map(Course::getCourseId)
                    .collect(Collectors.toList());

            if (courseIds.isEmpty()) {
                return new Page<>();
            }

            List<Long> filteredUnitIds = classUnitMapper.selectList(
                    new LambdaQueryWrapper<ClassUnit>()
                            .in(ClassUnit::getUnitId, unitIds)
                            .in(ClassUnit::getCourseId, courseIds)
            ).stream().map(ClassUnit::getUnitId).collect(Collectors.toList());
            
            if (filteredUnitIds.isEmpty()) {
                return new Page<>();
            }
            unitIds = filteredUnitIds;
        }

        // 查询这些教学班的选课记录
        LambdaQueryWrapper<CourseSelection> selWrapper = new LambdaQueryWrapper<>();
        selWrapper.in(CourseSelection::getUnitId, unitIds);
        selWrapper.eq(CourseSelection::getStatus, 1);
        List<Long> selectionIds = selectionMapper.selectList(selWrapper).stream()
                .map(CourseSelection::getSelectionId)
                .collect(Collectors.toList());

        if (selectionIds.isEmpty()) {
            return new Page<>();
        }

        Page<Score> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Score::getSelectionId, selectionIds);
        wrapper.orderByDesc(Score::getUpdateTime);

        IPage<Score> result = scoreMapper.selectPage(pageObj, wrapper);
        return result.convert(this::toVO);
    }

    @Override
    public IPage<ScoreVO> getMyScore(int page, int size, String semesterId) {
        // 获取当前登录学生
        String currentUsername = SecurityUtil.getCurrentUsername();
        if (currentUsername == null) {
            throw new RuntimeException("未登录");
        }

        Student student = studentMapper.selectOne(new LambdaQueryWrapper<Student>()
                .eq(Student::getStuId, currentUsername));
        if (student == null) {
            throw new RuntimeException("学生信息不存在");
        }

        return getPage(page, size, student.getStuId(), null, semesterId);
    }

    @Override
    public List<ScoreVO> getByStudent(String stuId, String semesterId) {
        LambdaQueryWrapper<CourseSelection> selWrapper = new LambdaQueryWrapper<>();
        selWrapper.eq(CourseSelection::getStuId, stuId);
        selWrapper.eq(StringUtils.hasText(semesterId), CourseSelection::getSemesterId, semesterId);
        selWrapper.eq(CourseSelection::getStatus, 1);

        List<CourseSelection> selections = selectionMapper.selectList(selWrapper);
        if (selections.isEmpty()) {
            return List.of();
        }

        List<Long> selectionIds = selections.stream()
                .map(CourseSelection::getSelectionId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Score::getSelectionId, selectionIds);

        return scoreMapper.selectList(wrapper).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ScoreVO> getByUnit(Long unitId) {
        LambdaQueryWrapper<CourseSelection> selWrapper = new LambdaQueryWrapper<>();
        selWrapper.eq(CourseSelection::getUnitId, unitId);
        selWrapper.eq(CourseSelection::getStatus, 1);

        List<CourseSelection> selections = selectionMapper.selectList(selWrapper);
        if (selections.isEmpty()) {
            return List.of();
        }

        List<Long> selectionIds = selections.stream()
                .map(CourseSelection::getSelectionId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Score::getSelectionId, selectionIds);
        wrapper.orderByDesc(Score::getTotalScore);

        return scoreMapper.selectList(wrapper).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    public ScoreVO getById(Long id) {
        Score score = scoreMapper.selectById(id);
        if (score == null) throw new RuntimeException("成绩记录不存在");
        return toVO(score);
    }

    @Override
    public Long findSelectionId(String stuId, String courseId, String semesterId) {
        // 先查找该学生在指定学期的所有有效选课
        LambdaQueryWrapper<CourseSelection> selWrapper = new LambdaQueryWrapper<>();
        selWrapper.eq(CourseSelection::getStuId, stuId);
        selWrapper.eq(CourseSelection::getStatus, 1);
        if (StringUtils.hasText(semesterId)) {
            selWrapper.eq(CourseSelection::getSemesterId, semesterId);
        }
        
        List<CourseSelection> selections = selectionMapper.selectList(selWrapper);
        if (selections.isEmpty()) return null;
        
        // 遍历选课记录，找到对应教学班是由于该课程的
        for (CourseSelection sel : selections) {
            ClassUnit unit = classUnitMapper.selectById(sel.getUnitId());
            if (unit != null && unit.getCourseId().equals(courseId)) {
                return sel.getSelectionId();
            }
        }
        
        return null;
    }

    @Override
    public void add(ScoreDTO dto) {
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Score::getSelectionId, dto.getSelectionId());
        if (scoreMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("该选课记录已有成绩");
        }

        // 校验考试是否已结束
        checkExamFinished(dto.getSelectionId());

        // 教师权限校验
        if (SecurityUtil.isTeacher()) {
            String teacherId = SecurityUtil.getCurrentUsername();
            CourseSelection selection = selectionMapper.selectById(dto.getSelectionId());
            if (selection != null) {
                ClassUnit unit = classUnitMapper.selectById(selection.getUnitId());
                if (unit != null) {
                    Long count = courseMapper.selectCount(new LambdaQueryWrapper<Course>()
                            .eq(Course::getCourseId, unit.getCourseId())
                            .inSql(Course::getCourseId, "select course_id from teacher_course where teacher_id = '" + teacherId + "'"));
                    if (count == 0) {
                        throw new RuntimeException("无权为此课程录入成绩");
                    }
                }
            }
        }

        Score score = new Score();
        BeanUtils.copyProperties(dto, score);
        // 处理前端字段名映射
        if (dto.getRegularScore() != null && score.getUsualScore() == null) {
            score.setUsualScore(dto.getRegularScore());
        }

        // 设置默认比例
        if (score.getUsualPercent() == null) score.setUsualPercent(30);
        if (score.getMidtermPercent() == null) score.setMidtermPercent(0);
        if (score.getFinalPercent() == null) score.setFinalPercent(70);

        calculateScore(score);
        score.setStatus(1);
        score.setInputTime(LocalDateTime.now());
        scoreMapper.insert(score);
    }

    @Override
    public void update(ScoreDTO dto) {
        Score existing = scoreMapper.selectById(dto.getScoreId());
        if (existing == null) {
            throw new RuntimeException("成绩记录不存在");
        }

        // 校验考试是否已结束
        checkExamFinished(existing.getSelectionId());

        // 教师权限校验
        if (SecurityUtil.isTeacher()) {
            String teacherId = SecurityUtil.getCurrentUsername();
            CourseSelection selection = selectionMapper.selectById(existing.getSelectionId());
            if (selection != null) {
                ClassUnit unit = classUnitMapper.selectById(selection.getUnitId());
                if (unit != null) {
                    Long count = courseMapper.selectCount(new LambdaQueryWrapper<Course>()
                            .eq(Course::getCourseId, unit.getCourseId())
                            .inSql(Course::getCourseId, "select course_id from teacher_course where teacher_id = '" + teacherId + "'"));
                    if (count == 0) {
                        throw new RuntimeException("无权为此课程修改成绩");
                    }
                }
            }
        }

        Score score = new Score();
        BeanUtils.copyProperties(dto, score);
        // 处理前端字段名映射
        if (dto.getRegularScore() != null && score.getUsualScore() == null) {
            score.setUsualScore(dto.getRegularScore());
        }
        // 如果前端只传递了score（总成绩），需要设置到finalScore
        if (dto.getScore() != null && score.getFinalScore() == null) {
            score.setFinalScore(dto.getScore());
        }
        calculateScore(score);
        score.setUpdateTime(LocalDateTime.now());
        scoreMapper.updateById(score);
    }

    @Override
    @Transactional
    public void batchAdd(List<ScoreDTO> dtoList) {
        for (ScoreDTO dto : dtoList) {
            // 校验考试是否已结束
            checkExamFinished(dto.getSelectionId());
            
            LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Score::getSelectionId, dto.getSelectionId());

            Score existing = scoreMapper.selectOne(wrapper);
            if (existing != null) {
                Score score = new Score();
                BeanUtils.copyProperties(dto, score);
                score.setScoreId(existing.getScoreId());
                calculateScore(score);
                score.setUpdateTime(LocalDateTime.now());
                scoreMapper.updateById(score);
            } else {
                Score score = new Score();
                BeanUtils.copyProperties(dto, score);
                if (score.getUsualPercent() == null) score.setUsualPercent(30);
                if (score.getMidtermPercent() == null) score.setMidtermPercent(0);
                if (score.getFinalPercent() == null) score.setFinalPercent(70);
                calculateScore(score);
                score.setStatus(1);
                score.setInputTime(LocalDateTime.now());
                scoreMapper.insert(score);
            }
        }
    }

    @Override
    public void delete(Long id) {
        scoreMapper.deleteById(id);
    }

    @Override
    public Map<String, Object> getStudentStatistics(String stuId) {
        Map<String, Object> result = new HashMap<>();

        List<ScoreVO> scores = getByStudent(stuId, null);

        if (scores.isEmpty()) {
            result.put("totalCredits", BigDecimal.ZERO);
            result.put("averageGpa", BigDecimal.ZERO);
            result.put("courseCount", 0);
            result.put("passCount", 0);
            return result;
        }

        BigDecimal totalCredits = BigDecimal.ZERO;
        BigDecimal totalGpaCredits = BigDecimal.ZERO;
        int passCount = 0;

        for (ScoreVO score : scores) {
            if (score.getTotalScore() != null && score.getCredit() != null) {
                if (score.getTotalScore().compareTo(new BigDecimal("60")) >= 0) {
                    totalCredits = totalCredits.add(score.getCredit());
                    passCount++;
                }
                if (score.getGpa() != null) {
                    totalGpaCredits = totalGpaCredits.add(score.getGpa().multiply(score.getCredit()));
                }
            }
        }

        BigDecimal averageGpa = BigDecimal.ZERO;
        if (totalCredits.compareTo(BigDecimal.ZERO) > 0) {
            averageGpa = totalGpaCredits.divide(totalCredits, 2, RoundingMode.HALF_UP);
        }

        result.put("totalCredits", totalCredits);
        result.put("averageGpa", averageGpa);
        result.put("courseCount", scores.size());
        result.put("passCount", passCount);

        return result;
    }

    private void checkExamFinished(Long selectionId) {
        CourseSelection selection = selectionMapper.selectById(selectionId);
        if (selection == null) return;
        
        ClassUnit unit = classUnitMapper.selectById(selection.getUnitId());
        if (unit == null) return;
        
        String status = checkCourseExamStatus(unit.getCourseId(), selection.getSemesterId());
        // 如果未开始，也禁止
        if ("未开始考试".equals(status)) {
             throw new RuntimeException("该课程考试尚未结束，无法录入成绩");
        }
        // 如果有其他禁止状态...
    }

    private void calculateScore(Score score) {
        BigDecimal usual = score.getUsualScore() != null ? score.getUsualScore() : BigDecimal.ZERO;
        BigDecimal mid = score.getMidtermScore() != null ? score.getMidtermScore() : BigDecimal.ZERO;
        BigDecimal finalS = score.getFinalScore() != null ? score.getFinalScore() : BigDecimal.ZERO;

        int usualP = score.getUsualPercent() != null ? score.getUsualPercent() : 30;
        int midP = score.getMidtermPercent() != null ? score.getMidtermPercent() : 0;
        int finalP = score.getFinalPercent() != null ? score.getFinalPercent() : 70;

        BigDecimal total = usual.multiply(new BigDecimal(usualP))
                .add(mid.multiply(new BigDecimal(midP)))
                .add(finalS.multiply(new BigDecimal(finalP)))
                .divide(new BigDecimal("100"), 1, RoundingMode.HALF_UP);

        score.setTotalScore(total);
        score.setGpa(calculateGpa(total));
    }

    private BigDecimal calculateGpa(BigDecimal score) {
        if (score.compareTo(new BigDecimal("90")) >= 0) return new BigDecimal("4.0");
        if (score.compareTo(new BigDecimal("85")) >= 0) return new BigDecimal("3.7");
        if (score.compareTo(new BigDecimal("82")) >= 0) return new BigDecimal("3.3");
        if (score.compareTo(new BigDecimal("78")) >= 0) return new BigDecimal("3.0");
        if (score.compareTo(new BigDecimal("75")) >= 0) return new BigDecimal("2.7");
        if (score.compareTo(new BigDecimal("72")) >= 0) return new BigDecimal("2.3");
        if (score.compareTo(new BigDecimal("68")) >= 0) return new BigDecimal("2.0");
        if (score.compareTo(new BigDecimal("64")) >= 0) return new BigDecimal("1.5");
        if (score.compareTo(new BigDecimal("60")) >= 0) return new BigDecimal("1.0");
        return BigDecimal.ZERO;
    }

    @Override
    public List<Map<String, Object>> getTeacherCourseStatus(String semesterId) {
        String currentUserId = SecurityUtil.getCurrentUsername();
        if (currentUserId == null) return List.of();
        
        List<Map<String, Object>> courses;
        
        if (SecurityUtil.isAdmin()) {
             // 管理员查看所有课程
             String sql = "SELECT DISTINCT c.course_id, c.course_name, cu.semester_id " +
                          "FROM course c " +
                          "JOIN class_unit cu ON c.course_id = cu.course_id " +
                          "WHERE 1=1 ";
             if (StringUtils.hasText(semesterId)) {
                sql += " AND cu.semester_id = ?";
                courses = jdbcTemplate.queryForList(sql, semesterId);
             } else {
                courses = jdbcTemplate.queryForList(sql);
             }
        } else {
             // 教师查看自己教授的课程
             String sql = "SELECT DISTINCT c.course_id, c.course_name, cu.semester_id " +
                          "FROM teacher_course tc " +
                          "JOIN course c ON tc.course_id = c.course_id " +
                          "JOIN class_unit cu ON c.course_id = cu.course_id " +
                          "WHERE tc.teacher_id = ? AND cu.teacher_id = ?";
             
             if (StringUtils.hasText(semesterId)) {
                 sql += " AND cu.semester_id = ?";
                 courses = jdbcTemplate.queryForList(sql, currentUserId, currentUserId, semesterId);
             } else {
                 courses = jdbcTemplate.queryForList(sql, currentUserId, currentUserId);
             }
        }
        
        List<Map<String, Object>> result = new ArrayList<>();
        // 去重 courseId + semesterId
        // 因为可能有多个教学班属于同一门课同一学期
        Map<String, Map<String, Object>> uniqueMap = new HashMap<>();
        
        for (Map<String, Object> c : courses) {
            String cid = (String) c.get("course_id");
            String sid = (String) c.get("semester_id");
            String key = cid + "_" + sid;
            
            if (!uniqueMap.containsKey(key)) {
                Map<String, Object> item = new HashMap<>(c);
                // 计算状态
                String status = checkCourseExamStatus(cid, sid);
                item.put("status", status);
                item.put("canImport", "考试结束待导入".equals(status) || "可以导入".equals(status) || "待导入".equals(status));
                uniqueMap.put(key, item);
            }
        }
        
        return new ArrayList<>(uniqueMap.values());
    }

    /**
     * 检查课程考试状态
     * 返回：未开始考试、考试结束待导入、未安排考试
     */
    private String checkCourseExamStatus(String courseId, String semesterId) {
        // 1. 检查是否有考试计划
        LambdaQueryWrapper<ExamPlan> planWrapper = new LambdaQueryWrapper<>();
        planWrapper.eq(ExamPlan::getSemesterId, semesterId);
        planWrapper.ge(ExamPlan::getStatus, 1); // 放宽到1 (包含草稿/已发布) 用于测试
        List<ExamPlan> plans = examPlanMapper.selectList(planWrapper);
        
        boolean hasPlan = false;
        boolean allFinished = true;
        
        for (ExamPlan plan : plans) {
            // 检查任务
            LambdaQueryWrapper<ExamTask> taskWrapper = new LambdaQueryWrapper<>();
            taskWrapper.eq(ExamTask::getPlanId, plan.getPlanId()).eq(ExamTask::getCourseId, courseId);
            ExamTask task = examTaskMapper.selectOne(taskWrapper);
            
            if (task != null) {
                hasPlan = true;
                List<ExamRoomArrangement> arrangements = arrangementMapper.selectList(
                        new LambdaQueryWrapper<ExamRoomArrangement>().eq(ExamRoomArrangement::getTaskId, task.getTaskId())
                );
                
                if (arrangements.isEmpty()) {
                    // 有任务但没排考场，视为未开始
                    return "未开始考试"; 
                }
                
                LocalDateTime now = LocalDateTime.now();
                for (ExamRoomArrangement arr : arrangements) {
                    LocalDateTime examEnd = LocalDateTime.of(arr.getExamDate(), arr.getEndTime());
                    if (now.isBefore(examEnd)) {
                        allFinished = false;
                        break;
                    }
                }
            }
            if (!allFinished) break;
        }
        
        if (!hasPlan) return "未开始考试"; // 或者 未安排考试
        
        if (allFinished) return "考试结束待导入";
        return "未开始考试";
    }

    private ScoreVO toVO(Score score) {
        ScoreVO vo = new ScoreVO();
        BeanUtils.copyProperties(score, vo);
        
        // 设置前端需要的字段别名
        vo.setRegularScore(score.getUsualScore());
        vo.setScore(score.getTotalScore());

        CourseSelection selection = selectionMapper.selectById(score.getSelectionId());
        if (selection != null) {
            vo.setStuId(selection.getStuId());
            vo.setUnitId(selection.getUnitId());
            vo.setSemesterId(selection.getSemesterId());

            Student student = studentMapper.selectById(selection.getStuId());
            if (student != null) {
                vo.setStuName(student.getStuName());
                vo.setClassId(student.getClassId());

                ClassInfo classInfo = classInfoMapper.selectById(student.getClassId());
                if (classInfo != null) vo.setClassName(classInfo.getClassName());
            }

            ClassUnit classUnit = classUnitMapper.selectById(selection.getUnitId());
            if (classUnit != null) {
                Course course = courseMapper.selectById(classUnit.getCourseId());
                if (course != null) {
                    vo.setCourseId(course.getCourseId());
                    vo.setCourseName(course.getCourseName());
                    vo.setCredit(course.getCredit());
                }

                Teacher teacher = teacherMapper.selectById(classUnit.getTeacherId());
                if (teacher != null) vo.setTeacherName(teacher.getTeacherName());
            }
            
            // 设置学期名称
            if (StringUtils.hasText(selection.getSemesterId())) {
                Semester semester = semesterMapper.selectById(selection.getSemesterId());
                if (semester != null) vo.setSemesterName(semester.getSemesterName());
            }
        }

        return vo;
    }
}