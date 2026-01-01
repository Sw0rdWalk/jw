package com.edu.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.dto.StudentDTO;
import com.edu.admin.dto.StudentQueryDTO;
import com.edu.admin.vo.StudentVO;

public interface StudentService {

    IPage<StudentVO> getStudentPage(StudentQueryDTO queryDTO);

    StudentVO getStudentById(String stuId);

    void addStudent(StudentDTO studentDTO);

    void updateStudent(StudentDTO studentDTO);

    void deleteStudent(String stuId);
}
