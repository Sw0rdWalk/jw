package com.edu.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.dto.CourseDTO;
import com.edu.admin.vo.CourseVO;

import java.util.List;

public interface CourseService {

    IPage<CourseVO> getPage(int page, int size, String name, String type, String collegeId, String teacherId);

    List<CourseVO> getAllCourses(String collegeId);

    CourseVO getById(String id);

    void add(CourseDTO dto);

    void update(CourseDTO dto);

    void delete(String id);
}