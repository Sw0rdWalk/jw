package com.edu.admin.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("college")
public class College {
    @TableId
    private String collegeId;
    private String collegeName;
    private String description;
    private LocalDateTime createTime;
}
