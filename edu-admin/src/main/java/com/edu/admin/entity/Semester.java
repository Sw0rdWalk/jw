package com.edu.admin.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("semester")
public class Semester {
    @TableId
    private String semesterId;
    private String semesterName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer weekCount;
    private LocalDateTime selectionStart;
    private LocalDateTime selectionEnd;
    private Integer isCurrent;
    private LocalDateTime createTime;
}
