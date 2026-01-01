package com.edu.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@TableName("exam_room_arrangement")
public class ExamRoomArrangement {
    @TableId(type = IdType.AUTO)
    private Long arrangementId;
    private Long taskId;
    private String roomId;
    private String targetClassId;
    private String targetClassId2;
    private LocalDate examDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer capacity;
    private Integer currentCount;
}
