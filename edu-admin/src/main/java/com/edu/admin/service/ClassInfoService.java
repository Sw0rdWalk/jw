package com.edu.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.dto.ClassDTO;
import com.edu.admin.vo.ClassVO;

import java.util.List;

public interface ClassInfoService {
    IPage<ClassVO> getPage(int page, int size, String name, String majorId);
    List<ClassVO> getAllClasses(String majorId);
    ClassVO getById(String id);
    void add(ClassDTO dto);
    void update(ClassDTO dto);
    void delete(String id);
}
