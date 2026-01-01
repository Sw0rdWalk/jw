package com.edu.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.dto.ClassroomDTO;
import com.edu.admin.vo.ClassroomVO;

public interface ClassroomService {
    IPage<ClassroomVO> getPage(int page, int size, String building, String type);
    java.util.List<ClassroomVO> getList();
    ClassroomVO getById(String id);
    void add(ClassroomDTO dto);
    void update(ClassroomDTO dto);
    void delete(String id);
}