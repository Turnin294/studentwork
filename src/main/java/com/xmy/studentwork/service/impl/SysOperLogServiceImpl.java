package com.xmy.studentwork.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.entity.SysOperLog;
import com.xmy.studentwork.mapper.SysOperLogMapper;
import com.xmy.studentwork.service.SysOperLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SysOperLogServiceImpl implements SysOperLogService {

    private final SysOperLogMapper operLogMapper;

    @Override
    public Page<SysOperLog> getLogPage(Integer page, Integer size, String operName, Integer status) {
        Page<SysOperLog> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<SysOperLog> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotBlank(operName)) {
            wrapper.like(SysOperLog::getOperName, operName);
        }
        if (status != null) {
            wrapper.eq(SysOperLog::getStatus, status);
        }

        wrapper.orderByDesc(SysOperLog::getOperTime);

        return operLogMapper.selectPage(pageInfo, wrapper);
    }
}
