package com.edu.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.admin.dto.SemesterDTO;
import com.edu.admin.entity.Semester;
import com.edu.admin.mapper.SemesterMapper;
import com.edu.admin.service.SemesterService;
import com.edu.admin.vo.SemesterVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SemesterServiceImpl implements SemesterService {

    private final SemesterMapper semesterMapper;

    @Override
    public IPage<SemesterVO> getPage(int pageNum, int pageSize) {
        Page<Semester> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Semester> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Semester::getSemesterId);

        IPage<Semester> result = semesterMapper.selectPage(page, wrapper);

        return result.convert(semester -> {
            SemesterVO vo = new SemesterVO();
            BeanUtils.copyProperties(semester, vo);
            return vo;
        });
    }

    @Override
    public List<SemesterVO> getAllSemesters() {
        LambdaQueryWrapper<Semester> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Semester::getSemesterId);
        return semesterMapper.selectList(wrapper).stream().map(semester -> {
            SemesterVO vo = new SemesterVO();
            BeanUtils.copyProperties(semester, vo);
            return vo;
        }).collect(java.util.stream.Collectors.toList());
    }

    @Override
    public SemesterVO getById(String id) {
        Semester semester = semesterMapper.selectById(id);
        if (semester == null) throw new RuntimeException("学期不存在");
        SemesterVO vo = new SemesterVO();
        BeanUtils.copyProperties(semester, vo);
        return vo;
    }

    @Override
    public SemesterVO getCurrent() {
        LambdaQueryWrapper<Semester> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Semester::getIsCurrent, 1);
        Semester semester = semesterMapper.selectOne(wrapper);
        if (semester == null) return null;
        SemesterVO vo = new SemesterVO();
        BeanUtils.copyProperties(semester, vo);
        return vo;
    }

    @Override
    public void add(SemesterDTO dto) {
        if (semesterMapper.selectById(dto.getSemesterId()) != null) {
            throw new RuntimeException("学期编号已存在");
        }
        Semester semester = new Semester();
        BeanUtils.copyProperties(dto, semester);
        semesterMapper.insert(semester);
    }

    @Override
    public void update(SemesterDTO dto) {
        if (semesterMapper.selectById(dto.getSemesterId()) == null) {
            throw new RuntimeException("学期不存在");
        }
        Semester semester = new Semester();
        BeanUtils.copyProperties(dto, semester);
        semesterMapper.updateById(semester);
    }

    @Override
    public void delete(String id) {
        semesterMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void setCurrent(String id) {
        // 先把所有学期设为非当前
        LambdaUpdateWrapper<Semester> resetWrapper = new LambdaUpdateWrapper<>();
        resetWrapper.set(Semester::getIsCurrent, 0);
        semesterMapper.update(null, resetWrapper);

        // 设置指定学期为当前
        LambdaUpdateWrapper<Semester> setWrapper = new LambdaUpdateWrapper<>();
        setWrapper.eq(Semester::getSemesterId, id);
        setWrapper.set(Semester::getIsCurrent, 1);
        semesterMapper.update(null, setWrapper);
    }
}