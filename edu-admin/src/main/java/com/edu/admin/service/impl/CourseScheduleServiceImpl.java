package com.edu.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.edu.admin.dto.CourseScheduleDTO;
import com.edu.admin.entity.*;
import com.edu.admin.mapper.*;
import com.edu.admin.service.CourseScheduleService;
import com.edu.admin.vo.CourseScheduleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseScheduleServiceImpl implements CourseScheduleService {

    private final CourseScheduleMapper scheduleMapper;
    private final ClassUnitMapper classUnitMapper;
    private final CourseMapper courseMapper;
    private final TeacherMapper teacherMapper;
    private final ClassroomMapper classroomMapper;
    private final SemesterMapper semesterMapper;
    private final ClassInfoMapper classInfoMapper;

    private static final String[] DAY_NAMES = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};

    @Override
    public void addSchedule(CourseScheduleDTO dto) {
        // 通过 课程+教师+班级+学期 获取或创建教学班ID
        Long unitId = getOrCreateUnit(dto);
        dto.setUnitId(unitId);

        // 检查冲突
        checkConflict(dto, null);
        
        CourseSchedule schedule = new CourseSchedule();
        BeanUtils.copyProperties(dto, schedule);
        schedule.setUnitId(unitId);
        schedule.setCreateTime(LocalDateTime.now());
        schedule.setUpdateTime(LocalDateTime.now());
        scheduleMapper.insert(schedule);
    }

    @Override
    public void updateSchedule(CourseScheduleDTO dto) {
        if (dto.getId() == null) {
            throw new RuntimeException("更新时ID不能为空");
        }

        // 获取或更新教学班关联
        Long unitId = getOrCreateUnit(dto);
        dto.setUnitId(unitId);
        
        // 检查冲突（排除自己）
        checkConflict(dto, dto.getId());
        
        CourseSchedule schedule = scheduleMapper.selectById(dto.getId());
        if (schedule == null) {
            throw new RuntimeException("课表记录不存在");
        }
        
        BeanUtils.copyProperties(dto, schedule);
        schedule.setUnitId(unitId);
        schedule.setUpdateTime(LocalDateTime.now());
        scheduleMapper.updateById(schedule);
    }

    @Override
    public void deleteSchedule(Long id) {
        scheduleMapper.deleteById(id);
    }

    @Override
    public List<CourseScheduleVO> getStudentSchedule(String stuId, String semesterId) {
        List<CourseSchedule> schedules = scheduleMapper.findByStudent(stuId, semesterId);
        return schedules.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public List<CourseScheduleVO> getTeacherSchedule(String teacherId, String semesterId) {
        List<CourseSchedule> schedules = scheduleMapper.findByTeacher(teacherId, semesterId);
        return schedules.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public List<CourseScheduleVO> getClassSchedule(String classId, String semesterId) {
        List<CourseSchedule> schedules = scheduleMapper.findByClass(classId, semesterId);
        return schedules.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public List<CourseScheduleVO> getAllSchedules(String semesterId) {
        LambdaQueryWrapper<CourseSchedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseSchedule::getSemesterId, semesterId);
        wrapper.orderByAsc(CourseSchedule::getDayOfWeek, CourseSchedule::getStartSection);
        List<CourseSchedule> schedules = scheduleMapper.selectList(wrapper);
        return schedules.stream().map(this::toVO).collect(Collectors.toList());
    }

    /**
     * 根据 课程+教师+班级+学期 获取现有的教学班，若无则创建一个
     */
    private Long getOrCreateUnit(CourseScheduleDTO dto) {
        if (dto.getUnitId() != null) return dto.getUnitId();

        LambdaQueryWrapper<ClassUnit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClassUnit::getCourseId, dto.getCourseId())
               .eq(ClassUnit::getTeacherId, dto.getTeacherId())
               .eq(ClassUnit::getSemesterId, dto.getSemesterId());
        
        // 如果有特定的 classId，则按 classId 查找
        if (org.springframework.util.StringUtils.hasText(dto.getClassId())) {
            wrapper.eq(ClassUnit::getClassId, dto.getClassId());
        }

        ClassUnit unit = classUnitMapper.selectOne(wrapper);
        if (unit != null) {
            return unit.getUnitId();
        }

        // 创建新的教学班记录
        unit = new ClassUnit();
        unit.setCourseId(dto.getCourseId());
        unit.setTeacherId(dto.getTeacherId());
        unit.setSemesterId(dto.getSemesterId());
        unit.setClassId(dto.getClassId());
        
        // 生成默认名称：课程名 + 班级名
        Course course = courseMapper.selectById(dto.getCourseId());
        String className = "教学班";
        if (org.springframework.util.StringUtils.hasText(dto.getClassId())) {
            ClassInfo ci = classInfoMapper.selectById(dto.getClassId());
            if (ci != null) className = ci.getClassName();
        }
        unit.setClassName((course != null ? course.getCourseName() : "") + "-" + className);
        
        unit.setCapacity(60);
        unit.setSelectedCount(0);
        unit.setStatus(1);
        unit.setCreateTime(LocalDateTime.now());
        
        classUnitMapper.insert(unit);
        return unit.getUnitId();
    }

    /**
     * 检查时间/教室冲突
     */
    private void checkConflict(CourseScheduleDTO dto, Long excludeId) {
        List<CourseSchedule> conflicts = scheduleMapper.findConflicts(
                dto.getSemesterId(),
                dto.getDayOfWeek(),
                dto.getRoomId(),
                dto.getStartSection(),
                dto.getEndSection(),
                dto.getWeekStart(),
                dto.getWeekEnd(),
                dto.getWeekType(),
                excludeId
        );
        
        if (!conflicts.isEmpty()) {
            CourseSchedule conflict = conflicts.get(0);
            ClassUnit unit = classUnitMapper.selectById(conflict.getUnitId());
            String courseName = unit != null ? getCourseNameByUnit(unit) : "未知课程";
            throw new RuntimeException("时间/教室冲突：" + DAY_NAMES[conflict.getDayOfWeek()] + 
                    " 第" + conflict.getStartSection() + "-" + conflict.getEndSection() + "节 " +
                    "已被「" + courseName + "」占用");
        }
    }

    /**
     * 将实体转换为VO
     */
    private CourseScheduleVO toVO(CourseSchedule schedule) {
        CourseScheduleVO vo = new CourseScheduleVO();
        BeanUtils.copyProperties(schedule, vo);
        
        // 填充教学班信息
        ClassUnit unit = classUnitMapper.selectById(schedule.getUnitId());
        if (unit != null) {
            String displayedClassName = unit.getClassName();
            if (unit.getClassId() != null) {
                ClassInfo ci = classInfoMapper.selectById(unit.getClassId());
                if (ci != null) {
                    displayedClassName = ci.getClassName();
                }
            }
            vo.setClassName(displayedClassName);
            vo.setTeacherId(unit.getTeacherId());
            vo.setCourseId(unit.getCourseId());
            
            // 填充课程名称
            Course course = courseMapper.selectById(unit.getCourseId());
            if (course != null) {
                vo.setCourseName(course.getCourseName());
            }
            
            // 填充教师姓名
            Teacher teacher = teacherMapper.selectById(unit.getTeacherId());
            if (teacher != null) {
                vo.setTeacherName(teacher.getTeacherName());
            }
        }
        
        // 填充教室名称
        if (schedule.getRoomId() != null) {
            Classroom room = classroomMapper.selectById(schedule.getRoomId());
            if (room != null) {
                vo.setRoomName(room.getRoomName());
            }
        }
        
        // 填充学期名称
        Semester semester = semesterMapper.selectById(schedule.getSemesterId());
        if (semester != null) {
            vo.setSemesterName(semester.getSemesterName());
        }
        
        // 生成文字描述
        vo.setDayOfWeekText(DAY_NAMES[schedule.getDayOfWeek()]);
        vo.setSectionText("第" + schedule.getStartSection() + "-" + schedule.getEndSection() + "节");
        vo.setWeekText(schedule.getWeekStart() + "-" + schedule.getWeekEnd() + "周");
        
        return vo;
    }

    private String getCourseNameByUnit(ClassUnit unit) {
        Course course = courseMapper.selectById(unit.getCourseId());
        return course != null ? course.getCourseName() : "未知课程";
    }
}
