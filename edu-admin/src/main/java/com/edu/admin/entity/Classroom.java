package com.edu.admin.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("classroom")
public class Classroom {
    @TableId
    private String roomId;
    private String roomName;
    private String building;
    private Integer floor;
    private Integer capacity;
    private String roomType;
    private Integer hasAc;
    private Integer hasMultimedia;
    private Integer status;
    private LocalDateTime createTime;
}
