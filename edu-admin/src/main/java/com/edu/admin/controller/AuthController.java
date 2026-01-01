package com.edu.admin.controller;

import com.edu.admin.common.result.Result;
import com.edu.admin.dto.LoginDTO;
import com.edu.admin.service.SysUserService;
import com.edu.admin.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SysUserService sysUserService;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginDTO loginDTO) {
        System.out.println("=== 进入 AuthController.login 方法 ===");
        System.out.println("收到的用户名: " + loginDTO.getUsername());
        System.out.println("收到的密码: " + loginDTO.getPassword());
        return Result.success(sysUserService.login(loginDTO));
    }


}