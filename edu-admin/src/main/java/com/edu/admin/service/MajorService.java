package com.edu.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.dto.MajorDTO;
import com.edu.admin.dto.MajorQueryDTO;
import com.edu.admin.vo.MajorVO;
import java.util.List;

public interface MajorService {

    IPage<MajorVO> getMajorPage(MajorQueryDTO queryDTO);

    List<MajorVO> getMajorsByCollegeId(String collegeId);

    MajorVO getMajorById(String majorId);

    void addMajor(MajorDTO majorDTO);

    void updateMajor(MajorDTO majorDTO);

    void deleteMajor(String majorId);
}
