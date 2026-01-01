package com.edu.admin.common.config;

import com.edu.admin.entity.SysUser;
import com.edu.admin.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class InitUserPasswordRunner implements CommandLineRunner {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        System.out.println("====== 开始初始化测试账号密码 ======");

        List<SysUser> users = sysUserMapper.selectList(null);

        for (SysUser user : users) {
            String username = user.getUsername();
            String rawPassword = null;

            // 管理员
            if ("ADMIN".equals(user.getRole())) {
                rawPassword = "123456";
            }
            // 教师：密码 = 工号
            else if ("TEACHER".equals(user.getRole())) {
                rawPassword = username;
            }
            // 学生：密码 = 学号后6位
            else if ("STUDENT".equals(user.getRole())) {
                if (username.length() >= 6) {
                    rawPassword = username.substring(username.length() - 6);
                }
            }

            if (rawPassword != null) {
                String encoded = passwordEncoder.encode(rawPassword);
                user.setPassword(encoded);
                sysUserMapper.updateById(user);

                System.out.println("✔ 用户 " + username + " 密码已初始化");
            }
        }

        System.out.println("====== 初始化密码完成 ======");
    }
}
