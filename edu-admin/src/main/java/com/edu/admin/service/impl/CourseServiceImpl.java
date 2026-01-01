package com.edu.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.admin.dto.CourseDTO;
import com.edu.admin.entity.College;
import com.edu.admin.entity.Course;
import com.edu.admin.mapper.CollegeMapper;
import com.edu.admin.mapper.CourseMapper;
import com.edu.admin.service.CourseService;
import com.edu.admin.vo.CourseVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseMapper courseMapper;
    private final CollegeMapper collegeMapper;

    @Override
    public IPage<CourseVO> getPage(int page, int size, String name, String type, String collegeId, String teacherId) {
        Page<Course> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        // name参数此刻实际承载了keyword，可能是名称也可能是ID
        if (StringUtils.hasText(name)) {
            wrapper.and(w -> w.like(Course::getCourseName, name)
                    .or().like(Course::getCourseId, name));
        }
        wrapper.eq(StringUtils.hasText(type), Course::getCourseType, type);
        wrapper.eq(StringUtils.hasText(collegeId), Course::getCollegeId, collegeId);

        // 如果传入了 teacherId，则只查询该教师关联的课程
        if (StringUtils.hasText(teacherId)) {
            // 使用 inSql 替代 Java 列表查询，回复到之前的逻辑
            wrapper.inSql(Course::getCourseId, "SELECT course_id FROM teacher_course WHERE teacher_id = '" + teacherId + "'");
        }

        IPage<Course> result = courseMapper.selectPage(pageObj, wrapper);

        return result.convert(course -> {
            CourseVO vo = new CourseVO();
            BeanUtils.copyProperties(course, vo);

            if (StringUtils.hasText(course.getCollegeId())) {
                College college = collegeMapper.selectById(course.getCollegeId());
                if (college != null) vo.setCollegeName(college.getCollegeName());
            }

            if (StringUtils.hasText(course.getPreCourseId())) {
                Course preCourse = courseMapper.selectById(course.getPreCourseId());
                if (preCourse != null) vo.setPreCourseName(preCourse.getCourseName());
            }
            return vo;
        });
    }

    @Override
    public List<CourseVO> getAllCourses(String collegeId) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(collegeId), Course::getCollegeId, collegeId);
        wrapper.orderByAsc(Course::getCourseId);
        return courseMapper.selectList(wrapper).stream().map(course -> {
            CourseVO vo = new CourseVO();
            BeanUtils.copyProperties(course, vo);
            if (StringUtils.hasText(course.getCollegeId())) {
                College college = collegeMapper.selectById(course.getCollegeId());
                if (college != null) vo.setCollegeName(college.getCollegeName());
            }
            return vo;
        }).collect(java.util.stream.Collectors.toList());
    }

    @Override
    public CourseVO getById(String id) {
        Course course = courseMapper.selectById(id);
        if (course == null) throw new RuntimeException("课程不存在");

        CourseVO vo = new CourseVO();
        BeanUtils.copyProperties(course, vo);

        if (StringUtils.hasText(course.getCollegeId())) {
            College college = collegeMapper.selectById(course.getCollegeId());
            if (college != null) vo.setCollegeName(college.getCollegeName());
        }

        if (StringUtils.hasText(course.getPreCourseId())) {
            Course preCourse = courseMapper.selectById(course.getPreCourseId());
            if (preCourse != null) vo.setPreCourseName(preCourse.getCourseName());
        }
        return vo;
    }

    @Override
    public void add(CourseDTO dto) {
        if (courseMapper.selectById(dto.getCourseId()) != null) {
            throw new RuntimeException("课程编号已存在");
        }
        Course course = new Course();
        BeanUtils.copyProperties(dto, course);
        courseMapper.insert(course);
    }

    @Override
    public void update(CourseDTO dto) {
        if (courseMapper.selectById(dto.getCourseId()) == null) {
            throw new RuntimeException("课程不存在");
        }
        Course course = new Course();
        BeanUtils.copyProperties(dto, course);
        courseMapper.updateById(course);
    }

    @Override
    public void delete(String id) {
        courseMapper.deleteById(id);
    }
}