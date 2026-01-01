package com.edu.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.admin.entity.Student;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StudentMapper extends BaseMapper<Student> {
}
