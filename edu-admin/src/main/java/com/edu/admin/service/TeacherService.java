package com.edu.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.dto.TeacherDTO;
import com.edu.admin.dto.TeacherQueryDTO;
import com.edu.admin.vo.TeacherVO;

public interface TeacherService {

    IPage<TeacherVO> getTeacherPage(TeacherQueryDTO queryDTO);

    TeacherVO getTeacherById(String teacherId);

    void addTeacher(TeacherDTO teacherDTO);

    void updateTeacher(TeacherDTO teacherDTO);

    void deleteTeacher(String teacherId);

    java.util.List<TeacherVO> getList(String collegeId, String courseId);
}
