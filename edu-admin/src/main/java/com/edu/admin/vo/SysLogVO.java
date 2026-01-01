package com.edu.admin.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SysLogVO {
    private Long logId;
    private Long userId;
    private String username;
    private String operation;
    private String method;
    private String params;
    private String ip;
    private Integer status;
    private String errorMsg;
    private LocalDateTime operationTime;
}
