package com.edu.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.dto.ScoreDTO;
import com.edu.admin.vo.ScoreVO;

import java.util.List;
import java.util.Map;

public interface ScoreService {
    IPage<ScoreVO> getPage(int page, int size, String stuKeyword, String courseKeyword, String semesterId);

    IPage<ScoreVO> getTeacherPage(int page, int size, String semesterId, String courseKeyword);

    IPage<ScoreVO> getMyScore(int page, int size, String semesterId);

    List<ScoreVO> getByStudent(String stuId, String semesterId);

    List<ScoreVO> getByUnit(Long unitId);

    ScoreVO getById(Long id);

    Long findSelectionId(String stuId, String courseId, String semesterId);

    void add(ScoreDTO dto);

    void update(ScoreDTO dto);

    void batchAdd(List<ScoreDTO> dtoList);

    void delete(Long id);

    Map<String, Object> getStudentStatistics(String stuId);

    List<Map<String, Object>> getTeacherCourseStatus(String semesterId);
}