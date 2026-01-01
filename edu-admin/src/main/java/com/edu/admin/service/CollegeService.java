package com.edu.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.dto.CollegeDTO;
import com.edu.admin.dto.CollegeQueryDTO;
import com.edu.admin.vo.CollegeVO;
import java.util.List;

public interface CollegeService {

    IPage<CollegeVO> getCollegePage(CollegeQueryDTO queryDTO);

    List<CollegeVO> getAllColleges();

    CollegeVO getCollegeById(String collegeId);

    void addCollege(CollegeDTO collegeDTO);

    void updateCollege(CollegeDTO collegeDTO);

    void deleteCollege(String collegeId);
}
