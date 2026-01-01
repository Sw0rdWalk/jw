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

        // 查询该教师的教学班
        LambdaQueryWrapper<ClassUnit> unitWrapper = new LambdaQueryWrapper<>();
        unitWrapper.eq(ClassUnit::getTeacherId, teacher.getTeacherId());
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
        // 先通过courseId查找教学班
        LambdaQueryWrapper<ClassUnit> unitWrapper = new LambdaQueryWrapper<>();
        unitWrapper.eq(ClassUnit::getCourseId, courseId);
        if (StringUtils.hasText(semesterId)) {
            unitWrapper.eq(ClassUnit::getSemesterId, semesterId);
        }
        List<ClassUnit> units = classUnitMapper.selectList(unitWrapper);
        
        if (units.isEmpty()) {
            return null;
        }
        
        // 查找该学生的选课记录
        List<Long> unitIds = units.stream().map(ClassUnit::getUnitId).collect(Collectors.toList());
        LambdaQueryWrapper<CourseSelection> selWrapper = new LambdaQueryWrapper<>();
        selWrapper.eq(CourseSelection::getStuId, stuId);
        selWrapper.in(CourseSelection::getUnitId, unitIds);
        selWrapper.eq(CourseSelection::getStatus, 1);
        
        CourseSelection selection = selectionMapper.selectOne(selWrapper);
        return selection != null ? selection.getSelectionId() : null;
    }

    @Override
    public void add(ScoreDTO dto) {
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Score::getSelectionId, dto.getSelectionId());
        if (scoreMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("该选课记录已有成绩");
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