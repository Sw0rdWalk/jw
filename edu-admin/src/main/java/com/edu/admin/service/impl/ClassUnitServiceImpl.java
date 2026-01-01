package com.edu.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.admin.dto.ClassUnitDTO;
import com.edu.admin.entity.ClassInfo;
import com.edu.admin.entity.ClassUnit;
import com.edu.admin.entity.Course;
import com.edu.admin.entity.CourseSelection;
import com.edu.admin.entity.Semester;
import com.edu.admin.entity.Teacher;
import com.edu.admin.mapper.ClassInfoMapper;
import com.edu.admin.mapper.ClassUnitMapper;
import com.edu.admin.mapper.CourseMapper;
import com.edu.admin.mapper.CourseSelectionMapper;
import com.edu.admin.mapper.SemesterMapper;
import com.edu.admin.mapper.TeacherMapper;
import com.edu.admin.service.ClassUnitService;
import com.edu.admin.vo.ClassUnitVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClassUnitServiceImpl implements ClassUnitService {

    private final ClassUnitMapper classUnitMapper;
    private final CourseMapper courseMapper;
    private final TeacherMapper teacherMapper;
    private final SemesterMapper semesterMapper;
    private final CourseSelectionMapper selectionMapper;

    @Override
    public IPage<ClassUnitVO> getPage(int page, int size, String courseId, String teacherId, String semesterId) {
        Page<ClassUnit> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<ClassUnit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(courseId), ClassUnit::getCourseId, courseId);
        if (StringUtils.hasText(teacherId)) {
            wrapper.inSql(ClassUnit::getCourseId, "select course_id from teacher_course where teacher_id = '" + teacherId + "'");
        }
        wrapper.eq(StringUtils.hasText(semesterId), ClassUnit::getSemesterId, semesterId);
        wrapper.orderByDesc(ClassUnit::getCreateTime);

        IPage<ClassUnit> result = classUnitMapper.selectPage(pageObj, wrapper);
        return result.convert(this::toVO);
    }

    @Override
    public List<ClassUnitVO> getList(String semesterId) {
        LambdaQueryWrapper<ClassUnit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(semesterId), ClassUnit::getSemesterId, semesterId);
        wrapper.orderByDesc(ClassUnit::getCreateTime);
        List<ClassUnit> list = classUnitMapper.selectList(wrapper);
        return list.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public IPage<ClassUnitVO> getAvailableCourses(int page, int size, String semesterId, String keyword, String stuId) {
        Page<ClassUnit> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<ClassUnit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(semesterId), ClassUnit::getSemesterId, semesterId);
        wrapper.eq(ClassUnit::getStatus, 1); // 只查询有效的教学班
        
        // 如果有关键词，搜索课程名称
        if (StringUtils.hasText(keyword)) {
            // 先通过课程名称查找课程ID
            LambdaQueryWrapper<Course> courseWrapper = new LambdaQueryWrapper<>();
            courseWrapper.like(Course::getCourseName, keyword);
            List<String> courseIds = courseMapper.selectList(courseWrapper).stream()
                    .map(Course::getCourseId)
                    .collect(Collectors.toList());
            if (!courseIds.isEmpty()) {
                wrapper.in(ClassUnit::getCourseId, courseIds);
            } else {
                return new Page<>();
            }
        }
        
        wrapper.orderByDesc(ClassUnit::getCreateTime);

        IPage<ClassUnit> result = classUnitMapper.selectPage(pageObj, wrapper);
        
        // 如果提供了stuId，标记学生是否已选
        if (StringUtils.hasText(stuId)) {
            return result.convert(classUnit -> {
                ClassUnitVO vo = toVO(classUnit);
                // 检查学生是否已选该课程
                LambdaQueryWrapper<CourseSelection> selWrapper = new LambdaQueryWrapper<>();
                selWrapper.eq(CourseSelection::getStuId, stuId);
                selWrapper.eq(CourseSelection::getUnitId, classUnit.getUnitId());
                selWrapper.eq(CourseSelection::getStatus, 1);
                vo.setIsPicked(selectionMapper.selectCount(selWrapper) > 0);
                return vo;
            });
        }
        
        return result.convert(this::toVO);
    }

    @Override
    public ClassUnitVO getById(Long id) {
        ClassUnit classUnit = classUnitMapper.selectById(id);
        if (classUnit == null) throw new RuntimeException("教学班不存在");
        return toVO(classUnit);
    }

    @Override
    public void add(ClassUnitDTO dto) {
        ClassUnit classUnit = new ClassUnit();
        BeanUtils.copyProperties(dto, classUnit);
        classUnit.setSelectedCount(0);
        classUnitMapper.insert(classUnit);
    }

    @Override
    public void update(ClassUnitDTO dto) {
        if (classUnitMapper.selectById(dto.getUnitId()) == null) {
            throw new RuntimeException("教学班不存在");
        }
        ClassUnit classUnit = new ClassUnit();
        BeanUtils.copyProperties(dto, classUnit);
        classUnitMapper.updateById(classUnit);
    }

    @Override
    public void delete(Long id) {
        classUnitMapper.deleteById(id);
    }

    private ClassUnitVO toVO(ClassUnit classUnit) {
        ClassUnitVO vo = new ClassUnitVO();
        BeanUtils.copyProperties(classUnit, vo);

        Course course = courseMapper.selectById(classUnit.getCourseId());
        if (course != null) vo.setCourseName(course.getCourseName());

        Teacher teacher = teacherMapper.selectById(classUnit.getTeacherId());
        if (teacher != null) vo.setTeacherName(teacher.getTeacherName());

        Semester semester = semesterMapper.selectById(classUnit.getSemesterId());
        if (semester != null) vo.setSemesterName(semester.getSemesterName());

        // 设置前端需要的字段
        vo.setUsed(classUnit.getSelectedCount() != null ? classUnit.getSelectedCount() : 0);
        vo.setRemain(Math.max(0, (classUnit.getCapacity() != null ? classUnit.getCapacity() : 0) - vo.getUsed()));

        return vo;
    }
}