package com.xmy.studentwork.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.entity.InternChange;
import com.xmy.studentwork.entity.dto.InternChangeDTO;

public interface InternChangeService {
    /**
     * 提交变更申请
     */
    void submitChange(Long userId, InternChangeDTO dto);

    /**
     * 获取我的变更记录
     */
    Page<InternChange> getMyChanges(Long userId, Integer page, Integer size);

    /**
     * 教师获取变更申请列表
     */
    Page<InternChange> getPendingChanges(Integer page, Integer size);

    /**
     * 审核变更申请
     */
    void auditChange(Long changeId, Integer status, String auditReason);
}
