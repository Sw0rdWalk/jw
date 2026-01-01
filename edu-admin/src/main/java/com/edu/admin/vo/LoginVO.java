package com.edu.admin.vo;

import lombok.Data;

@Data
public class LoginVO {

    private Long id;
    private String username;
    private String realName;
    private String role;
    private String avatar;
    private String token;
}