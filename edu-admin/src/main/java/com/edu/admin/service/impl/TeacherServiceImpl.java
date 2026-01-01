package com.edu.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.admin.dto.TeacherDTO;
import com.edu.admin.dto.TeacherQueryDTO;
import com.edu.admin.entity.College;
import com.edu.admin.entity.Teacher;
import com.edu.admin.entity.SysUser;
import com.edu.admin.mapper.CollegeMapper;
import com.edu.admin.mapper.TeacherMapper;
import com.edu.admin.mapper.SysUserMapper;
import com.edu.admin.service.TeacherService;
import com.edu.admin.vo.TeacherVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    private final TeacherMapper teacherMapper;
    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final CollegeMapper collegeMapper;

    @Override
    public IPage<TeacherVO> getTeacherPage(TeacherQueryDTO queryDTO) {
        Page<Teacher> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(queryDTO.getKeyword())) {
            wrapper.and(w -> w.like(Teacher::getTeacherId, queryDTO.getKeyword())
                    .or().like(Teacher::getTeacherName, queryDTO.getKeyword()));
        } else {
            wrapper.like(StringUtils.hasText(queryDTO.getTeacherId()), Teacher::getTeacherId, queryDTO.getTeacherId());
            wrapper.like(StringUtils.hasText(queryDTO.getTeacherName()), Teacher::getTeacherName, queryDTO.getTeacherName());
        }
        wrapper.eq(StringUtils.hasText(queryDTO.getCollegeId()), Teacher::getCollegeId, queryDTO.getCollegeId());
        wrapper.eq(StringUtils.hasText(queryDTO.getTitle()), Teacher::getTitle, queryDTO.getTitle());
        wrapper.orderByAsc(Teacher::getTeacherId);

        IPage<Teacher> teacherPage = teacherMapper.selectPage(page, wrapper);

        return teacherPage.convert(teacher -> {
            TeacherVO vo = new TeacherVO();
            BeanUtils.copyProperties(teacher, vo);
            if (StringUtils.hasText(teacher.getCollegeId())) {
                College college = collegeMapper.selectById(teacher.getCollegeId());
                if (college != null) {
                    vo.setCollegeName(college.getCollegeName());
                }
            }
            return vo;
        });
    }

    @Override
    public TeacherVO getTeacherById(String teacherId) {
        Teacher teacher = teacherMapper.selectById(teacherId);
        if (teacher == null) {
            throw new RuntimeException("教师不存在");
        }
        TeacherVO vo = new TeacherVO();
        BeanUtils.copyProperties(teacher, vo);
        if (StringUtils.hasText(teacher.getCollegeId())) {
            College college = collegeMapper.selectById(teacher.getCollegeId());
            if (college != null) {
                vo.setCollegeName(college.getCollegeName());
            }
        }
        return vo;
    }

    @Override
    @Transactional
    public void addTeacher(TeacherDTO teacherDTO) {
        Teacher existing = teacherMapper.selectById(teacherDTO.getTeacherId());
        if (existing != null) {
            throw new RuntimeException("工号已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(teacherDTO.getTeacherId());
        user.setPassword(passwordEncoder.encode("123456"));
        user.setRealName(teacherDTO.getTeacherName());
        user.setRole("TEACHER");
        user.setStatus(1);
        sysUserMapper.insert(user);

        Teacher teacher = new Teacher();
        BeanUtils.copyProperties(teacherDTO, teacher);
        teacher.setUserId(user.getId());
        teacherMapper.insert(teacher);
    }

    @Override
    public void updateTeacher(TeacherDTO teacherDTO) {
        Teacher existing = teacherMapper.selectById(teacherDTO.getTeacherId());
        if (existing == null) {
            throw new RuntimeException("教师不存在");
        }

        Teacher teacher = new Teacher();
        BeanUtils.copyProperties(teacherDTO, teacher);
        teacher.setUserId(existing.getUserId());
        teacherMapper.updateById(teacher);

        SysUser user = sysUserMapper.selectById(existing.getUserId());
        if (user != null) {
            user.setRealName(teacherDTO.getTeacherName());
            sysUserMapper.updateById(user);
        }
    }

    @Override
    @Transactional
    public void deleteTeacher(String teacherId) {
        Teacher teacher = teacherMapper.selectById(teacherId);
        if (teacher == null) {
            throw new RuntimeException("教师不存在");
        }
        teacherMapper.deleteById(teacherId);
        if (teacher.getUserId() != null) {
            sysUserMapper.deleteById(teacher.getUserId());
        }
    }

    @Override
    public java.util.List<TeacherVO> getList(String collegeId, String courseId) {
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(collegeId), Teacher::getCollegeId, collegeId);
        if (StringUtils.hasText(courseId)) {
            wrapper.inSql(Teacher::getTeacherId, "select teacher_id from teacher_course where course_id = '" + courseId + "'");
        }
        wrapper.orderByAsc(Teacher::getTeacherId);
        return teacherMapper.selectList(wrapper).stream().map(teacher -> {
            TeacherVO vo = new TeacherVO();
            BeanUtils.copyProperties(teacher, vo);
            if (StringUtils.hasText(teacher.getCollegeId())) {
                College college = collegeMapper.selectById(teacher.getCollegeId());
                if (college != null) {
                    vo.setCollegeName(college.getCollegeName());
                }
            }
            return vo;
        }).collect(java.util.stream.Collectors.toList());
    }
}