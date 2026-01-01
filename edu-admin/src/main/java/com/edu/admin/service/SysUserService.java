package com.edu.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.edu.admin.dto.LoginDTO;
import com.edu.admin.entity.SysUser;
import com.edu.admin.vo.LoginVO;

public interface SysUserService extends IService<SysUser> {

    LoginVO login(LoginDTO loginDTO);

    SysUser getByUsername(String username);
}