package com.xmy.studentwork.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.entity.InternLeave;
import com.xmy.studentwork.entity.dto.InternLeaveDTO;

public interface InternLeaveService {
    /**
     * 提交请假申请
     */
    void submitLeave(Long userId, InternLeaveDTO dto);

    /**
     * 获取我的请假记录
     */
    Page<InternLeave> getMyLeaves(Long userId, Integer page, Integer size);

    /**
     * 教师获取待审核请假
     */
    Page<com.xmy.studentwork.entity.vo.InternLeaveVO> getPendingLeaves(Integer page, Integer size);

    /**
     * 审核请假申请
     */
    void auditLeave(Long leaveId, Integer status, String auditReason);
}
