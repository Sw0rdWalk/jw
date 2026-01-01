package com.edu.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.dto.SemesterDTO;
import com.edu.admin.vo.SemesterVO;

import java.util.List;

public interface SemesterService {
    IPage<SemesterVO> getPage(int page, int size);
    List<SemesterVO> getAllSemesters();
    SemesterVO getById(String id);
    SemesterVO getCurrent();
    void add(SemesterDTO dto);
    void update(SemesterDTO dto);
    void delete(String id);
    void setCurrent(String id);
}