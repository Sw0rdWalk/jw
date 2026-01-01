package com.edu.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.dto.ScheduleDTO;
import com.edu.admin.vo.ScheduleVO;
import java.util.List;

public interface ScheduleService {
    IPage<ScheduleVO> getPage(int page, int size, String semesterId, Long unitId);
    List<ScheduleVO> getByUnitId(Long unitId);
    void add(ScheduleDTO dto);
    void update(ScheduleDTO dto);
    void delete(Long id);
}