package com.edu.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.edu.admin.common.util.SecurityUtil;
import com.edu.admin.dto.UpdatePasswordDTO;
import com.edu.admin.dto.UpdateProfileDTO;
import com.edu.admin.entity.Student;
import com.edu.admin.entity.Teacher;
import com.edu.admin.mapper.StudentMapper;
import com.edu.admin.mapper.TeacherMapper;
import com.edu.admin.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final com.edu.admin.mapper.SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Map<String, Object> getCurrentUserInfo(String username) {
        String role = SecurityUtil.getCurrentUserRole();
        Map<String, Object> info = new HashMap<>();
        
        if ("STUDENT".equals(role)) {
            Student student = studentMapper.selectById(username);
            if (student != null) {
                info.put("username", student.getStuId());
                info.put("realName", student.getStuName());
                info.put("phone", student.getPhone());
                info.put("email", student.getEmail());
                info.put("role", role);
                // 补充性别等信息
                info.put("gender", student.getGender());
                info.put("className", student.getClassId()); // 暂时先放ID，如果需要名称要联查
            }
        } else if ("TEACHER".equals(role)) {
            Teacher teacher = teacherMapper.selectById(username);
            if (teacher != null) {
                info.put("username", teacher.getTeacherId());
                info.put("realName", teacher.getTeacherName());
                info.put("phone", teacher.getPhone());
                info.put("email", teacher.getEmail());
                info.put("role", role);
            }
        }
        
        return info;
    }

    @Override
    public void updateProfile(String username, UpdateProfileDTO dto) {
        String role = SecurityUtil.getCurrentUserRole();
        
        if ("STUDENT".equals(role)) {
            LambdaUpdateWrapper<Student> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(Student::getStuId, username);
            wrapper.set(dto.getPhone() != null, Student::getPhone, dto.getPhone());
            wrapper.set(dto.getEmail() != null, Student::getEmail, dto.getEmail());
            studentMapper.update(null, wrapper);
        } else if ("TEACHER".equals(role)) {
            LambdaUpdateWrapper<Teacher> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(Teacher::getTeacherId, username);
            wrapper.set(dto.getPhone() != null, Teacher::getPhone, dto.getPhone());
            wrapper.set(dto.getEmail() != null, Teacher::getEmail, dto.getEmail());
            teacherMapper.update(null, wrapper);
        }
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void updatePassword(String username, UpdatePasswordDTO dto) {
        String role = SecurityUtil.getCurrentUserRole();
        String newPwd = passwordEncoder.encode(dto.getNewPassword());
        
        // 1. 验证旧密码 (需要不仅仅检查student表，因为登录是用sys_user表，最好检查sys_user表或者保证两者同步)
        // 这里我们主要检查并更新SysUser，因为登录是靠SysUser
        
        com.edu.admin.entity.SysUser sysUser = sysUserMapper.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.edu.admin.entity.SysUser>()
                .eq(com.edu.admin.entity.SysUser::getUsername, username)
        );
        
        if (sysUser == null) {
            throw new RuntimeException("系统用户不存在");
        }
        
        if (!passwordEncoder.matches(dto.getOldPassword(), sysUser.getPassword())) {
            throw new RuntimeException("旧密码错误");
        }
        
        // 2. 更新SysUser密码
        sysUser.setPassword(newPwd);
        sysUserMapper.updateById(sysUser);
        
        // 3. 同步更新业务表密码 (保持一致性)
        if ("STUDENT".equals(role)) {
            LambdaUpdateWrapper<Student> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(Student::getStuId, username);
            wrapper.set(Student::getPassword, newPwd);
            studentMapper.update(null, wrapper);
        } else if ("TEACHER".equals(role)) {
            LambdaUpdateWrapper<Teacher> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(Teacher::getTeacherId, username);
            wrapper.set(Teacher::getPassword, newPwd);
            teacherMapper.update(null, wrapper);
        }
    }
}
