package com.edu.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.admin.dto.TrainingPlanDTO;
import com.edu.admin.entity.College;
import com.edu.admin.entity.Course;
import com.edu.admin.entity.Major;
import com.edu.admin.entity.TrainingPlan;
import com.edu.admin.mapper.CollegeMapper;
import com.edu.admin.mapper.CourseMapper;
import com.edu.admin.mapper.MajorMapper;
import com.edu.admin.mapper.TrainingPlanMapper;
import com.edu.admin.service.TrainingPlanService;
import com.edu.admin.vo.TrainingPlanVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrainingPlanServiceImpl implements TrainingPlanService {

    private final TrainingPlanMapper planMapper;
    private final MajorMapper majorMapper;
    private final CollegeMapper collegeMapper;
    private final CourseMapper courseMapper;

    @Override
    public IPage<TrainingPlanVO> getPage(int page, int size, String majorId, Integer grade, Integer semesterNo) {
        Page<TrainingPlan> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<TrainingPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(majorId), TrainingPlan::getMajorId, majorId);
        wrapper.eq(grade != null, TrainingPlan::getGrade, grade);
        wrapper.eq(semesterNo != null, TrainingPlan::getSemesterNo, semesterNo);
        wrapper.orderByAsc(TrainingPlan::getSemesterNo);

        IPage<TrainingPlan> result = planMapper.selectPage(pageObj, wrapper);
        return result.convert(this::toVO);
    }

    @Override
    public List<TrainingPlanVO> getByMajorAndGrade(String majorId, Integer grade) {
        LambdaQueryWrapper<TrainingPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainingPlan::getMajorId, majorId);
        wrapper.eq(TrainingPlan::getGrade, grade);
        wrapper.orderByAsc(TrainingPlan::getSemesterNo);

        return planMapper.selectList(wrapper).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    public TrainingPlanVO getById(Long id) {
        TrainingPlan plan = planMapper.selectById(id);
        if (plan == null) throw new RuntimeException("培养方案不存在");
        return toVO(plan);
    }

    @Override
    public void add(TrainingPlanDTO dto) {
        LambdaQueryWrapper<TrainingPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainingPlan::getMajorId, dto.getMajorId());
        wrapper.eq(TrainingPlan::getGrade, dto.getGrade());
        wrapper.eq(TrainingPlan::getCourseId, dto.getCourseId());
        if (planMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("该课程已在培养方案中");
        }

        TrainingPlan plan = new TrainingPlan();
        BeanUtils.copyProperties(dto, plan);
        planMapper.insert(plan);
    }

    @Override
    public void update(TrainingPlanDTO dto) {
        if (planMapper.selectById(dto.getPlanId()) == null) {
            throw new RuntimeException("培养方案不存在");
        }
        TrainingPlan plan = new TrainingPlan();
        BeanUtils.copyProperties(dto, plan);
        planMapper.updateById(plan);
    }

    @Override
    public void delete(Long id) {
        planMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void batchAdd(List<TrainingPlanDTO> dtoList) {
        for (TrainingPlanDTO dto : dtoList) {
            LambdaQueryWrapper<TrainingPlan> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(TrainingPlan::getMajorId, dto.getMajorId());
            wrapper.eq(TrainingPlan::getGrade, dto.getGrade());
            wrapper.eq(TrainingPlan::getCourseId, dto.getCourseId());

            if (planMapper.selectCount(wrapper) == 0) {
                TrainingPlan plan = new TrainingPlan();
                BeanUtils.copyProperties(dto, plan);
                planMapper.insert(plan);
            }
        }
    }

    private TrainingPlanVO toVO(TrainingPlan plan) {
        TrainingPlanVO vo = new TrainingPlanVO();
        BeanUtils.copyProperties(plan, vo);

        Major major = majorMapper.selectById(plan.getMajorId());
        if (major != null) {
            vo.setMajorName(major.getMajorName());
            vo.setCollegeId(major.getCollegeId());

            College college = collegeMapper.selectById(major.getCollegeId());
            if (college != null) vo.setCollegeName(college.getCollegeName());
        }

        Course course = courseMapper.selectById(plan.getCourseId());
        if (course != null) {
            vo.setCourseName(course.getCourseName());
            vo.setCredit(course.getCredit());
            vo.setHours(course.getHours());
            vo.setCourseType(course.getCourseType());
        }

        return vo;
    }
}