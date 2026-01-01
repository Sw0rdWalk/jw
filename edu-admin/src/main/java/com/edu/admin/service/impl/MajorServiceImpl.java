package com.edu.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.admin.dto.MajorDTO;
import com.edu.admin.dto.MajorQueryDTO;
import com.edu.admin.entity.College;
import com.edu.admin.entity.Major;
import com.edu.admin.mapper.CollegeMapper;
import com.edu.admin.mapper.MajorMapper;
import com.edu.admin.service.MajorService;
import com.edu.admin.vo.MajorVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MajorServiceImpl implements MajorService {

    private final MajorMapper majorMapper;
    private final CollegeMapper collegeMapper;

    @Override
    public IPage<MajorVO> getMajorPage(MajorQueryDTO queryDTO) {
        Page<Major> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        LambdaQueryWrapper<Major> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(queryDTO.getKeyword())) {
            wrapper.and(w -> w.like(Major::getMajorId, queryDTO.getKeyword())
                    .or().like(Major::getMajorName, queryDTO.getKeyword()));
        } else {
            wrapper.like(StringUtils.hasText(queryDTO.getMajorId()), Major::getMajorId, queryDTO.getMajorId());
            wrapper.like(StringUtils.hasText(queryDTO.getMajorName()), Major::getMajorName, queryDTO.getMajorName());
        }
        wrapper.eq(StringUtils.hasText(queryDTO.getCollegeId()), Major::getCollegeId, queryDTO.getCollegeId());
        wrapper.orderByAsc(Major::getMajorId);

        IPage<Major> majorPage = majorMapper.selectPage(page, wrapper);

        return majorPage.convert(major -> {
            MajorVO vo = new MajorVO();
            BeanUtils.copyProperties(major, vo);
            College college = collegeMapper.selectById(major.getCollegeId());
            if (college != null) {
                vo.setCollegeName(college.getCollegeName());
            }
            return vo;
        });
    }

    @Override
    public List<MajorVO> getMajorsByCollegeId(String collegeId) {
        LambdaQueryWrapper<Major> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(collegeId), Major::getCollegeId, collegeId);
        List<Major> majors = majorMapper.selectList(wrapper);
        return majors.stream().map(major -> {
            MajorVO vo = new MajorVO();
            BeanUtils.copyProperties(major, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public MajorVO getMajorById(String majorId) {
        Major major = majorMapper.selectById(majorId);
        if (major == null) {
            throw new RuntimeException("专业不存在");
        }
        MajorVO vo = new MajorVO();
        BeanUtils.copyProperties(major, vo);
        College college = collegeMapper.selectById(major.getCollegeId());
        if (college != null) {
            vo.setCollegeName(college.getCollegeName());
        }
        return vo;
    }

    @Override
    public void addMajor(MajorDTO majorDTO) {
        Major existing = majorMapper.selectById(majorDTO.getMajorId());
        if (existing != null) {
            throw new RuntimeException("专业编号已存在");
        }
        Major major = new Major();
        BeanUtils.copyProperties(majorDTO, major);
        majorMapper.insert(major);
    }

    @Override
    public void updateMajor(MajorDTO majorDTO) {
        Major existing = majorMapper.selectById(majorDTO.getMajorId());
        if (existing == null) {
            throw new RuntimeException("专业不存在");
        }
        Major major = new Major();
        BeanUtils.copyProperties(majorDTO, major);
        majorMapper.updateById(major);
    }

    @Override
    public void deleteMajor(String majorId) {
        Major major = majorMapper.selectById(majorId);
        if (major == null) {
            throw new RuntimeException("专业不存在");
        }
        majorMapper.deleteById(majorId);
    }
}