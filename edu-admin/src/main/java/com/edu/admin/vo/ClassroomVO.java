package com.edu.admin.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ClassroomVO {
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
