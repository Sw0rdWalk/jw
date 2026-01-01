package com.edu.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.admin.dto.StudentDTO;
import com.edu.admin.dto.StudentQueryDTO;
import com.edu.admin.entity.ClassInfo;
import com.edu.admin.entity.Student;
import com.edu.admin.entity.SysUser;
import com.edu.admin.mapper.ClassInfoMapper;
import com.edu.admin.mapper.StudentMapper;
import com.edu.admin.mapper.SysUserMapper;
import com.edu.admin.service.StudentService;
import com.edu.admin.vo.StudentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentMapper studentMapper;
    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final ClassInfoMapper classInfoMapper;

    @Override
    public IPage<StudentVO> getStudentPage(StudentQueryDTO queryDTO) {
        Page<Student> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        // 支持keyword合并搜索学号和姓名
        if (StringUtils.hasText(queryDTO.getKeyword())) {
            wrapper.and(w -> w.like(Student::getStuId, queryDTO.getKeyword())
                    .or().like(Student::getStuName, queryDTO.getKeyword()));
        } else {
            wrapper.like(StringUtils.hasText(queryDTO.getStuId()), Student::getStuId, queryDTO.getStuId());
            wrapper.like(StringUtils.hasText(queryDTO.getStuName()), Student::getStuName, queryDTO.getStuName());
        }
        wrapper.eq(StringUtils.hasText(queryDTO.getClassId()), Student::getClassId, queryDTO.getClassId());
        wrapper.eq(queryDTO.getStatus() != null, Student::getStatus, queryDTO.getStatus());
        wrapper.orderByAsc(Student::getStuId);

        IPage<Student> studentPage = studentMapper.selectPage(page, wrapper);

        return studentPage.convert(student -> {
            StudentVO vo = new StudentVO();
            BeanUtils.copyProperties(student, vo);
            if (StringUtils.hasText(student.getClassId())) {
                ClassInfo classInfo = classInfoMapper.selectById(student.getClassId());
                if (classInfo != null) {
                    vo.setClassName(classInfo.getClassName());
                }
            }
            return vo;
        });
    }

    @Override
    public StudentVO getStudentById(String stuId) {
        Student student = studentMapper.selectById(stuId);
        if (student == null) {
            throw new RuntimeException("学生不存在");
        }
        StudentVO vo = new StudentVO();
        BeanUtils.copyProperties(student, vo);
        if (StringUtils.hasText(student.getClassId())) {
            ClassInfo classInfo = classInfoMapper.selectById(student.getClassId());
            if (classInfo != null) {
                vo.setClassName(classInfo.getClassName());
            }
        }
        return vo;
    }

    @Override
    @Transactional
    public void addStudent(StudentDTO studentDTO) {
        Student existing = studentMapper.selectById(studentDTO.getStuId());
        if (existing != null) {
            throw new RuntimeException("学号已存在");
        }

        // 创建系统用户账号
        SysUser user = new SysUser();
        user.setUsername(studentDTO.getStuId());
        user.setPassword(passwordEncoder.encode("123456"));
        user.setRealName(studentDTO.getStuName());
        user.setRole("STUDENT");
        user.setStatus(1);
        sysUserMapper.insert(user);

        // 创建学生记录
        Student student = new Student();
        BeanUtils.copyProperties(studentDTO, student);
        student.setUserId(user.getId());
        if (student.getStatus() == null) {
            student.setStatus(1);
        }
        studentMapper.insert(student);
    }

    @Override
    public void updateStudent(StudentDTO studentDTO) {
        Student existing = studentMapper.selectById(studentDTO.getStuId());
        if (existing == null) {
            throw new RuntimeException("学生不存在");
        }

        Student student = new Student();
        BeanUtils.copyProperties(studentDTO, student);
        student.setUserId(existing.getUserId());
        studentMapper.updateById(student);

        // 同步更新用户表的真实姓名
        SysUser user = sysUserMapper.selectById(existing.getUserId());
        if (user != null) {
            user.setRealName(studentDTO.getStuName());
            sysUserMapper.updateById(user);
        }
    }

    @Override
    @Transactional
    public void deleteStudent(String stuId) {
        Student student = studentMapper.selectById(stuId);
        if (student == null) {
            throw new RuntimeException("学生不存在");
        }
        studentMapper.deleteById(stuId);
        // 同时删除关联的用户账号
        if (student.getUserId() != null) {
            sysUserMapper.deleteById(student.getUserId());
        }
    }
}