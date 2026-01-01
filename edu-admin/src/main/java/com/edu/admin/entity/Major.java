package com.edu.admin.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("major")
public class Major {
    @TableId
    private String majorId;
    private String majorName;
    private String collegeId;
    private Integer educationYear;
    private String degree;
    private LocalDateTime createTime;
}
