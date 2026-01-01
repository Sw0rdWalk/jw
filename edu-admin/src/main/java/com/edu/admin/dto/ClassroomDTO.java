package com.edu.admin.dto;

import lombok.Data;

@Data
public class ClassroomDTO {
    private String roomId;
    private String roomName;
    private String building;
    private Integer floor;
    private Integer capacity;
    private String roomType;
    private Integer hasAc;
    private Integer hasMultimedia;
    private Integer status;
}
