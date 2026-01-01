package com.edu.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.admin.entity.SysLog;
import com.edu.admin.mapper.SysLogMapper;
import com.edu.admin.service.SysLogService;
import com.edu.admin.vo.SysLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SysLogServiceImpl implements SysLogService {

    private final SysLogMapper logMapper;

    @Override
    public IPage<SysLogVO> getPage(int page, int size, String username, String operation, Integer status) {
        Page<SysLog> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<SysLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(username), SysLog::getUsername, username);
        wrapper.like(StringUtils.hasText(operation), SysLog::getOperation, operation);
        wrapper.eq(status != null, SysLog::getStatus, status);
        wrapper.orderByDesc(SysLog::getOperationTime);

        IPage<SysLog> result = logMapper.selectPage(pageObj, wrapper);
        return result.convert(log -> {
            SysLogVO vo = new SysLogVO();
            BeanUtils.copyProperties(log, vo);
            return vo;
        });
    }

    @Override
    public void save(SysLog log) {
        logMapper.insert(log);
    }

    @Override
    public void clearBefore(int days) {
        LambdaQueryWrapper<SysLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(SysLog::getOperationTime, LocalDateTime.now().minusDays(days));
        logMapper.delete(wrapper);
    }
}