package com.xmy.studentwork.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.entity.SysOperLog;

public interface SysOperLogService {

    /**
     * 分页查询操作日志
     *
     * @param page     页码
     * @param size     每页大小
     * @param operName 操作人员 (模糊查询)
     * @param status   状态 (0正常 1异常)
     * @return 分页结果
     */
    Page<SysOperLog> getLogPage(Integer page, Integer size, String operName, Integer status);
}
