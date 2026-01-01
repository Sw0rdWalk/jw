package com.edu.admin.vo;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class SemesterVO {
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
