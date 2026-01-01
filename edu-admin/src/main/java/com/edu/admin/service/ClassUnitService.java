package com.edu.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.dto.ClassUnitDTO;
import com.edu.admin.vo.ClassUnitVO;

public interface ClassUnitService {
    IPage<ClassUnitVO> getPage(int page, int size, String courseId, String teacherId, String semesterId);
    IPage<ClassUnitVO> getAvailableCourses(int page, int size, String semesterId, String keyword, String stuId);
    java.util.List<ClassUnitVO> getList(String semesterId);
    ClassUnitVO getById(Long id);
    void add(ClassUnitDTO dto);
    void update(ClassUnitDTO dto);
    void delete(Long id);
}