package com.edu.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.edu.admin.common.util.SecurityUtil;
import com.edu.admin.dto.UpdatePasswordDTO;
import com.edu.admin.dto.UpdateProfileDTO;
import com.edu.admin.entity.College;
import com.edu.admin.entity.Major;
import com.edu.admin.entity.ClassInfo;
import com.edu.admin.entity.Student;
import com.edu.admin.entity.Teacher;
import com.edu.admin.mapper.*;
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
    private final SysUserMapper sysUserMapper;
    private final ClassInfoMapper classInfoMapper;
    private final CollegeMapper collegeMapper;
    private final MajorMapper majorMapper;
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
                info.put("gender", student.getGender());
                info.put("birthDate", student.getBirthDate());
                info.put("enrollmentDate", student.getEnrollmentDate());
                info.put("address", student.getAddress());
                
                // 关联信息
                if (student.getClassId() != null) {
                    ClassInfo ci = classInfoMapper.selectById(student.getClassId());
                    if (ci != null) {
                        info.put("classId", ci.getClassId());
                        info.put("className", ci.getClassName());
                        
                        Major major = majorMapper.selectById(ci.getMajorId());
                        if (major != null) {
                            info.put("majorName", major.getMajorName());
                            
                            College college = collegeMapper.selectById(major.getCollegeId());
                            if (college != null) {
                                info.put("collegeName", college.getCollegeName());
                            }
                        }
                    }
                }
            }
        } else if ("TEACHER".equals(role)) {
            Teacher teacher = teacherMapper.selectById(username);
            if (teacher != null) {
                info.put("username", teacher.getTeacherId());
                info.put("realName", teacher.getTeacherName());
                info.put("phone", teacher.getPhone());
                info.put("email", teacher.getEmail());
                info.put("role", role);
                info.put("gender", teacher.getGender());
                info.put("birthDate", teacher.getBirthDate());
                info.put("title", teacher.getTitle());
                info.put("education", teacher.getEducation());
                info.put("office", teacher.getOffice());
                info.put("teachCourse", teacher.getTeachCourse());
                
                if (teacher.getCollegeId() != null) {
                    College college = collegeMapper.selectById(teacher.getCollegeId());
                    if (college != null) {
                        info.put("collegeName", college.getCollegeName());
                    }
                }
            }
        } else {
            // ADMIN 或者其他辅助角色从 SysUser 表拿基础信息
            com.edu.admin.entity.SysUser user = sysUserMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.edu.admin.entity.SysUser>()
                    .eq(com.edu.admin.entity.SysUser::getUsername, username)
            );
            if (user != null) {
                info.put("username", user.getUsername());
                info.put("realName", user.getRealName());
                info.put("role", user.getRole());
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
