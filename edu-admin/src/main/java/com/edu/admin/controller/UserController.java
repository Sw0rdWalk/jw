package com.edu.admin.controller;

import com.edu.admin.common.result.Result;
import com.edu.admin.common.util.SecurityUtil;
import com.edu.admin.dto.UpdatePasswordDTO;
import com.edu.admin.dto.UpdateProfileDTO;
import com.edu.admin.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/info")
    public Result<Map<String, Object>> getCurrentUserInfo() {
        String username = SecurityUtil.getCurrentUsername();
        if (username == null) {
            throw new RuntimeException("未登录");
        }
        return Result.success(userService.getCurrentUserInfo(username));
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody UpdateProfileDTO dto) {
        String username = SecurityUtil.getCurrentUsername();
        if (username == null) {
            throw new RuntimeException("未登录");
        }
        userService.updateProfile(username, dto);
        return Result.success();
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody UpdatePasswordDTO dto) {
        String username = SecurityUtil.getCurrentUsername();
        if (username == null) {
            throw new RuntimeException("未登录");
        }
        userService.updatePassword(username, dto);
        return Result.success();
    }
}
