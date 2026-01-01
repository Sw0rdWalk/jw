package com.edu.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.edu.admin.entity.SysLog;
import com.edu.admin.vo.SysLogVO;

public interface SysLogService {
    IPage<SysLogVO> getPage(int page, int size, String username, String operation, Integer status);
    void save(SysLog log);
    void clearBefore(int days);
}