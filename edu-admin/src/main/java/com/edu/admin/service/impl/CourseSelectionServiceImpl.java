package com.edu.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.admin.dto.CourseSelectionDTO;
import com.edu.admin.entity.*;
import com.edu.admin.mapper.*;
import com.edu.admin.service.CourseSelectionService;
import com.edu.admin.vo.CourseSelectionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseSelectionServiceImpl implements CourseSelectionService {

    private final CourseSelectionMapper selectionMapper;
    private final ClassUnitMapper classUnitMapper;
    private final CourseMapper courseMapper;
    private final TeacherMapper teacherMapper;
    private final StudentMapper studentMapper;
    private final SemesterMapper semesterMapper;

    @Override
    public IPage<CourseSelectionVO> getPage(int page, int size, String stuId, String stuKeyword, String courseKeyword, String teacherId, Long unitId, String semesterId) {
        Page<CourseSelection> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<CourseSelection> wrapper = new LambdaQueryWrapper<>();
        
        // 基础条件
        wrapper.eq(StringUtils.hasText(stuId), CourseSelection::getStuId, stuId);
        wrapper.eq(unitId != null, CourseSelection::getUnitId, unitId);
        wrapper.eq(StringUtils.hasText(semesterId), CourseSelection::getSemesterId, semesterId);
        wrapper.eq(CourseSelection::getStatus, 1);
        
        // 学生关键字搜索（学号或姓名）
        if (StringUtils.hasText(stuKeyword)) {
            LambdaQueryWrapper<Student> stuWrapper = new LambdaQueryWrapper<>();
            stuWrapper.and(w -> w.like(Student::getStuId, stuKeyword).or().like(Student::getStuName, stuKeyword));
            List<String> stuIds = studentMapper.selectList(stuWrapper).stream()
                    .map(Student::getStuId)
                    .collect(Collectors.toList());
            if (!stuIds.isEmpty()) {
                wrapper.in(CourseSelection::getStuId, stuIds);
            } else {
                return new Page<>();
            }
        }
        
        // 课程关键字搜索
        if (StringUtils.hasText(courseKeyword)) {
            LambdaQueryWrapper<Course> courseWrapper = new LambdaQueryWrapper<>();
            courseWrapper.and(w -> w.like(Course::getCourseName, courseKeyword)
                    .or().like(Course::getCourseId, courseKeyword));
            List<String> courseIds = courseMapper.selectList(courseWrapper).stream()
                    .map(Course::getCourseId)
                    .collect(Collectors.toList());
            if (!courseIds.isEmpty()) {
                LambdaQueryWrapper<ClassUnit> unitWrapper = new LambdaQueryWrapper<>();
                unitWrapper.in(ClassUnit::getCourseId, courseIds);
                List<Long> unitIds = classUnitMapper.selectList(unitWrapper).stream()
                        .map(ClassUnit::getUnitId)
                        .collect(Collectors.toList());
                if (!unitIds.isEmpty()) {
                    wrapper.in(CourseSelection::getUnitId, unitIds);
                } else {
                    return new Page<>();
                }
            } else {
                return new Page<>();
            }
        }
        
        // 教师筛选
        if (StringUtils.hasText(teacherId)) {
            LambdaQueryWrapper<ClassUnit> unitWrapper = new LambdaQueryWrapper<>();
            unitWrapper.inSql(ClassUnit::getCourseId, "SELECT course_id FROM teacher_course WHERE teacher_id = '" + teacherId + "'");
            List<Long> unitIds = classUnitMapper.selectList(unitWrapper).stream()
                    .map(ClassUnit::getUnitId)
                    .collect(Collectors.toList());
            if (!unitIds.isEmpty()) {
                wrapper.in(CourseSelection::getUnitId, unitIds);
            } else {
                return new Page<>();
            }
        }
        
        wrapper.orderByDesc(CourseSelection::getSelectionTime);

        IPage<CourseSelection> result = selectionMapper.selectPage(pageObj, wrapper);
        return result.convert(this::toVO);
    }

    @Override
    public List<CourseSelectionVO> getByStudent(String stuId, String semesterId) {
        LambdaQueryWrapper<CourseSelection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseSelection::getStuId, stuId);
        wrapper.eq(StringUtils.hasText(semesterId), CourseSelection::getSemesterId, semesterId);
        wrapper.eq(CourseSelection::getStatus, 1);

        return selectionMapper.selectList(wrapper).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void select(CourseSelectionDTO dto) {
        LambdaQueryWrapper<CourseSelection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseSelection::getStuId, dto.getStuId());
        wrapper.eq(CourseSelection::getUnitId, dto.getUnitId());
        wrapper.eq(CourseSelection::getStatus, 1);
        if (selectionMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("已选择该课程");
        }

        ClassUnit classUnit = classUnitMapper.selectById(dto.getUnitId());
        if (classUnit == null) throw new RuntimeException("教学班不存在");
        if (classUnit.getSelectedCount() >= classUnit.getCapacity()) {
            throw new RuntimeException("选课人数已满");
        }

        CourseSelection selection = new CourseSelection();
        BeanUtils.copyProperties(dto, selection);
        // 自动从教学班获取学期ID
        if (!StringUtils.hasText(selection.getSemesterId())) {
            selection.setSemesterId(classUnit.getSemesterId());
        }
        selection.setSelectionTime(LocalDateTime.now());
        selection.setStatus(1);
        selectionMapper.insert(selection);

        classUnit.setSelectedCount(classUnit.getSelectedCount() + 1);
        classUnitMapper.updateById(classUnit);
    }

    @Override
    @Transactional
    public void drop(Long selectionId) {
        CourseSelection selection = selectionMapper.selectById(selectionId);
        if (selection == null || selection.getStatus() != 1) {
            throw new RuntimeException("选课记录不存在");
        }

        LambdaUpdateWrapper<CourseSelection> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(CourseSelection::getSelectionId, selectionId);
        updateWrapper.set(CourseSelection::getStatus, 2);
        selectionMapper.update(null, updateWrapper);

        ClassUnit classUnit = classUnitMapper.selectById(selection.getUnitId());
        if (classUnit != null && classUnit.getSelectedCount() > 0) {
            classUnit.setSelectedCount(classUnit.getSelectedCount() - 1);
            classUnitMapper.updateById(classUnit);
        }
    }

    private CourseSelectionVO toVO(CourseSelection selection) {
        CourseSelectionVO vo = new CourseSelectionVO();
        BeanUtils.copyProperties(selection, vo);

        Student student = studentMapper.selectById(selection.getStuId());
        if (student != null) vo.setStuName(student.getStuName());

        ClassUnit classUnit = classUnitMapper.selectById(selection.getUnitId());
        if (classUnit != null) {
            Course course = courseMapper.selectById(classUnit.getCourseId());
            if (course != null) vo.setCourseName(course.getCourseName());

            Teacher teacher = teacherMapper.selectById(classUnit.getTeacherId());
            if (teacher != null) vo.setTeacherName(teacher.getTeacherName());
            
            // 设置前端需要的字段
            vo.setCapacity(classUnit.getCapacity());
            vo.setUsed(classUnit.getSelectedCount() != null ? classUnit.getSelectedCount() : 0);
            vo.setRemain(Math.max(0, (classUnit.getCapacity() != null ? classUnit.getCapacity() : 0) - vo.getUsed()));
            
            // 格式化选课时间
            if (selection.getSelectionTime() != null) {
                vo.setSelectTime(selection.getSelectionTime().toString());
            }
        }
        
        // 设置学期名称
        if (StringUtils.hasText(selection.getSemesterId())) {
            Semester semester = semesterMapper.selectById(selection.getSemesterId());
            if (semester != null) vo.setSemesterName(semester.getSemesterName());
        }

        return vo;
    }
}