package com.edu.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.admin.dto.ScheduleDTO;
import com.edu.admin.entity.*;
import com.edu.admin.mapper.*;
import com.edu.admin.service.ScheduleService;
import com.edu.admin.vo.ScheduleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {

    private final ScheduleMapper scheduleMapper;
    private final ClassUnitMapper classUnitMapper;
    private final CourseMapper courseMapper;
    private final TeacherMapper teacherMapper;
    private final ClassroomMapper classroomMapper;

    @Override
    public IPage<ScheduleVO> getPage(int page, int size, String semesterId, Long unitId) {
        Page<Schedule> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<Schedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(semesterId), Schedule::getSemesterId, semesterId);
        wrapper.eq(unitId != null, Schedule::getUnitId, unitId);

        IPage<Schedule> result = scheduleMapper.selectPage(pageObj, wrapper);
        return result.convert(this::toVO);
    }

    @Override
    public List<ScheduleVO> getByUnitId(Long unitId) {
        LambdaQueryWrapper<Schedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Schedule::getUnitId, unitId);
        return scheduleMapper.selectList(wrapper).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    public void add(ScheduleDTO dto) {
        Schedule schedule = new Schedule();
        BeanUtils.copyProperties(dto, schedule);
        scheduleMapper.insert(schedule);
    }

    @Override
    public void update(ScheduleDTO dto) {
        if (scheduleMapper.selectById(dto.getScheduleId()) == null) {
            throw new RuntimeException("课表记录不存在");
        }
        Schedule schedule = new Schedule();
        BeanUtils.copyProperties(dto, schedule);
        scheduleMapper.updateById(schedule);
    }

    @Override
    public void delete(Long id) {
        scheduleMapper.deleteById(id);
    }

    private ScheduleVO toVO(Schedule schedule) {
        ScheduleVO vo = new ScheduleVO();
        BeanUtils.copyProperties(schedule, vo);

        ClassUnit classUnit = classUnitMapper.selectById(schedule.getUnitId());
        if (classUnit != null) {
            Course course = courseMapper.selectById(classUnit.getCourseId());
            if (course != null) vo.setCourseName(course.getCourseName());

            Teacher teacher = teacherMapper.selectById(classUnit.getTeacherId());
            if (teacher != null) vo.setTeacherName(teacher.getTeacherName());
        }

        Classroom classroom = classroomMapper.selectById(schedule.getRoomId());
        if (classroom != null) vo.setRoomName(classroom.getRoomName());

        return vo;
    }
}