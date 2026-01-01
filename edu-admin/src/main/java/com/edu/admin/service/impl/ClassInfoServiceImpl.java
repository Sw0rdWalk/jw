package com.edu.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.admin.dto.ClassDTO;
import com.edu.admin.entity.ClassInfo;
import com.edu.admin.entity.Major;
import com.edu.admin.mapper.ClassInfoMapper;
import com.edu.admin.mapper.MajorMapper;
import com.edu.admin.service.ClassInfoService;
import com.edu.admin.vo.ClassVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClassInfoServiceImpl implements ClassInfoService {

    private final ClassInfoMapper classInfoMapper;
    private final MajorMapper majorMapper;

    @Override
    public IPage<ClassVO> getPage(int pageNum, int pageSize, String name, String majorId) {
        Page<ClassInfo> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ClassInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(name), ClassInfo::getClassName, name);
        wrapper.eq(StringUtils.hasText(majorId), ClassInfo::getMajorId, majorId);

        IPage<ClassInfo> result = classInfoMapper.selectPage(page, wrapper);

        return result.convert(classInfo -> {
            ClassVO vo = new ClassVO();
            BeanUtils.copyProperties(classInfo, vo);

            Major major = majorMapper.selectById(classInfo.getMajorId());
            if (major != null) {
                vo.setMajorName(major.getMajorName());
            }
            return vo;
        });
    }

    @Override
    public List<ClassVO> getAllClasses(String majorId) {
        LambdaQueryWrapper<ClassInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(majorId), ClassInfo::getMajorId, majorId);
        wrapper.orderByAsc(ClassInfo::getClassName);

        return classInfoMapper.selectList(wrapper).stream().map(classInfo -> {
            ClassVO vo = new ClassVO();
            BeanUtils.copyProperties(classInfo, vo);
            Major major = majorMapper.selectById(classInfo.getMajorId());
            if (major != null) {
                vo.setMajorName(major.getMajorName());
            }
            return vo;
        }).collect(java.util.stream.Collectors.toList());
    }

    @Override
    public ClassVO getById(String id) {
        ClassInfo classInfo = classInfoMapper.selectById(id);
        if (classInfo == null) {
            throw new RuntimeException("班级不存在");
        }
        ClassVO vo = new ClassVO();
        BeanUtils.copyProperties(classInfo, vo);

        Major major = majorMapper.selectById(classInfo.getMajorId());
        if (major != null) {
            vo.setMajorName(major.getMajorName());
        }
        return vo;
    }

    @Override
    public void add(ClassDTO dto) {
        if (classInfoMapper.selectById(dto.getClassId()) != null) {
            throw new RuntimeException("班级编号已存在");
        }
        ClassInfo classInfo = new ClassInfo();
        BeanUtils.copyProperties(dto, classInfo);
        classInfoMapper.insert(classInfo);
    }

    @Override
    public void update(ClassDTO dto) {
        if (classInfoMapper.selectById(dto.getClassId()) == null) {
            throw new RuntimeException("班级不存在");
        }
        ClassInfo classInfo = new ClassInfo();
        BeanUtils.copyProperties(dto, classInfo);
        classInfoMapper.updateById(classInfo);
    }

    @Override
    public void delete(String id) {
        classInfoMapper.deleteById(id);
    }
}