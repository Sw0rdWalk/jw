package com.edu.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.admin.dto.CollegeDTO;
import com.edu.admin.dto.CollegeQueryDTO;
import com.edu.admin.entity.College;
import com.edu.admin.mapper.CollegeMapper;
import com.edu.admin.service.CollegeService;
import com.edu.admin.vo.CollegeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CollegeServiceImpl implements CollegeService {

    private final CollegeMapper collegeMapper;

    @Override
    public IPage<CollegeVO> getCollegePage(CollegeQueryDTO queryDTO) {
        Page<College> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        LambdaQueryWrapper<College> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(queryDTO.getKeyword())) {
            wrapper.and(w -> w.like(College::getCollegeId, queryDTO.getKeyword())
                    .or().like(College::getCollegeName, queryDTO.getKeyword()));
        } else {
            wrapper.like(StringUtils.hasText(queryDTO.getCollegeId()), College::getCollegeId, queryDTO.getCollegeId());
            wrapper.like(StringUtils.hasText(queryDTO.getCollegeName()), College::getCollegeName, queryDTO.getCollegeName());
        }
        wrapper.orderByAsc(College::getCollegeId);

        IPage<College> collegePage = collegeMapper.selectPage(page, wrapper);

        return collegePage.convert(college -> {
            CollegeVO vo = new CollegeVO();
            BeanUtils.copyProperties(college, vo);
            return vo;
        });
    }

    @Override
    public List<CollegeVO> getAllColleges() {
        List<College> colleges = collegeMapper.selectList(null);
        return colleges.stream().map(college -> {
            CollegeVO vo = new CollegeVO();
            BeanUtils.copyProperties(college, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public CollegeVO getCollegeById(String collegeId) {
        College college = collegeMapper.selectById(collegeId);
        if (college == null) {
            throw new RuntimeException("学院不存在");
        }
        CollegeVO vo = new CollegeVO();
        BeanUtils.copyProperties(college, vo);
        return vo;
    }

    @Override
    public void addCollege(CollegeDTO collegeDTO) {
        College existing = collegeMapper.selectById(collegeDTO.getCollegeId());
        if (existing != null) {
            throw new RuntimeException("学院编号已存在");
        }
        College college = new College();
        BeanUtils.copyProperties(collegeDTO, college);
        collegeMapper.insert(college);
    }

    @Override
    public void updateCollege(CollegeDTO collegeDTO) {
        College existing = collegeMapper.selectById(collegeDTO.getCollegeId());
        if (existing == null) {
            throw new RuntimeException("学院不存在");
        }
        College college = new College();
        BeanUtils.copyProperties(collegeDTO, college);
        collegeMapper.updateById(college);
    }

    @Override
    public void deleteCollege(String collegeId) {
        College college = collegeMapper.selectById(collegeId);
        if (college == null) {
            throw new RuntimeException("学院不存在");
        }
        collegeMapper.deleteById(collegeId);
    }
}