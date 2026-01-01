package com.edu.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.dto.CourseSelectionDTO;
import com.edu.admin.vo.CourseSelectionVO;
import java.util.List;

public interface CourseSelectionService {
    IPage<CourseSelectionVO> getPage(int page, int size, String stuId, String stuKeyword, String courseKeyword, String teacherId, Long unitId, String semesterId);
    List<CourseSelectionVO> getByStudent(String stuId, String semesterId);
    void select(CourseSelectionDTO dto);
    void drop(Long selectionId);
}