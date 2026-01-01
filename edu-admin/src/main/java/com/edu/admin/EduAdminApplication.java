package com.edu.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.edu.admin.mapper") // 确保只在这里扫描一次
public class EduAdminApplication {
    public static void main(String[] args) {
        SpringApplication.run(EduAdminApplication.class, args);
    }
}