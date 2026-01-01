package com.edu.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.admin.dto.ClassroomDTO;
import com.edu.admin.entity.Classroom;
import com.edu.admin.mapper.ClassroomMapper;
import com.edu.admin.service.ClassroomService;
import com.edu.admin.vo.ClassroomVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ClassroomServiceImpl implements ClassroomService {

    private final ClassroomMapper classroomMapper;

    @Override
    public IPage<ClassroomVO> getPage(int pageNum, int pageSize, String building, String type) {
        Page<Classroom> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Classroom> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(building)) {
            // building参数复用为keyword，进行模糊查询
            wrapper.and(w -> w.like(Classroom::getBuilding, building)
                    .or().like(Classroom::getRoomName, building)
                    .or().like(Classroom::getRoomId, building));
        }
        wrapper.eq(StringUtils.hasText(type), Classroom::getRoomType, type);

        IPage<Classroom> result = classroomMapper.selectPage(page, wrapper);

        return result.convert(classroom -> {
            ClassroomVO vo = new ClassroomVO();
            BeanUtils.copyProperties(classroom, vo);
            return vo;
        });
    }

    @Override
    public java.util.List<ClassroomVO> getList() {
        java.util.List<Classroom> list = classroomMapper.selectList(null);
        return list.stream().map(classroom -> {
            ClassroomVO vo = new ClassroomVO();
            BeanUtils.copyProperties(classroom, vo);
            return vo;
        }).collect(java.util.stream.Collectors.toList());
    }

    @Override
    public ClassroomVO getById(String id) {
        Classroom classroom = classroomMapper.selectById(id);
        if (classroom == null) throw new RuntimeException("教室不存在");
        ClassroomVO vo = new ClassroomVO();
        BeanUtils.copyProperties(classroom, vo);
        return vo;
    }

    @Override
    public void add(ClassroomDTO dto) {
        if (classroomMapper.selectById(dto.getRoomId()) != null) {
            throw new RuntimeException("教室编号已存在");
        }
        Classroom classroom = new Classroom();
        BeanUtils.copyProperties(dto, classroom);
        classroomMapper.insert(classroom);
    }

    @Override
    public void update(ClassroomDTO dto) {
        if (classroomMapper.selectById(dto.getRoomId()) == null) {
            throw new RuntimeException("教室不存在");
        }
        Classroom classroom = new Classroom();
        BeanUtils.copyProperties(dto, classroom);
        classroomMapper.updateById(classroom);
    }

    @Override
    public void delete(String id) {
        classroomMapper.deleteById(id);
    }
}