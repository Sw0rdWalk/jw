package com.edu.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.dto.TrainingPlanDTO;
import com.edu.admin.vo.TrainingPlanVO;

import java.util.List;

public interface TrainingPlanService {
    IPage<TrainingPlanVO> getPage(int page, int size, String majorId, Integer grade, Integer semesterNo);
    List<TrainingPlanVO> getByMajorAndGrade(String majorId, Integer grade);
    TrainingPlanVO getById(Long id);
    void add(TrainingPlanDTO dto);
    void update(TrainingPlanDTO dto);
    void delete(Long id);
    void batchAdd(List<TrainingPlanDTO> dtoList);
}