package com.edu.admin.service;

import com.edu.admin.dto.UpdatePasswordDTO;
import com.edu.admin.dto.UpdateProfileDTO;

import java.util.Map;

public interface UserService {
    Map<String, Object> getCurrentUserInfo(String username);
    void updateProfile(String username, UpdateProfileDTO dto);
    void updatePassword(String username, UpdatePasswordDTO dto);
}
