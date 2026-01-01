package com.edu.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.common.result.Result;
import com.edu.admin.dto.StudentDTO;
import com.edu.admin.dto.StudentQueryDTO;
import com.edu.admin.service.StudentService;
import com.edu.admin.vo.StudentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping("/page")
    public Result<IPage<StudentVO>> getStudentPage(StudentQueryDTO queryDTO) {
        String currentRole = com.edu.admin.common.util.SecurityUtil.getCurrentUserRole();
        String currentUsername = com.edu.admin.common.util.SecurityUtil.getCurrentUsername();
        if ("TEACHER".equals(currentRole) && currentUsername != null) {
            queryDTO.setTeacherId(currentUsername);
        }
        return Result.success(studentService.getStudentPage(queryDTO));
    }

    @GetMapping("/{stuId}")
    public Result<StudentVO> getStudentById(@PathVariable String stuId) {
        return Result.success(studentService.getStudentById(stuId));
    }

    @PostMapping
    public Result<Void> addStudent(@RequestBody StudentDTO studentDTO) {
        studentService.addStudent(studentDTO);
        return Result.success();
    }

    @PutMapping
    public Result<Void> updateStudent(@RequestBody StudentDTO studentDTO) {
        studentService.updateStudent(studentDTO);
        return Result.success();
    }

    @DeleteMapping("/{stuId}")
    public Result<Void> deleteStudent(@PathVariable String stuId) {
        studentService.deleteStudent(stuId);
        return Result.success();
    }
}
