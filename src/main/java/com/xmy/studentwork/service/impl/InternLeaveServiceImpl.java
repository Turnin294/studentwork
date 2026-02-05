package com.xmy.studentwork.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.entity.InternApply;
import com.xmy.studentwork.entity.InternLeave;
import com.xmy.studentwork.entity.dto.InternLeaveDTO;
import com.xmy.studentwork.mapper.InternApplyMapper;
import com.xmy.studentwork.mapper.InternLeaveMapper;
import com.xmy.studentwork.service.InternLeaveService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class InternLeaveServiceImpl implements InternLeaveService {

    private final InternLeaveMapper internLeaveMapper;
    private final InternApplyMapper internApplyMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitLeave(Long userId, InternLeaveDTO dto) {
        // 1. Check if user has an active internship
        InternApply activeApply = internApplyMapper.selectOne(new LambdaQueryWrapper<InternApply>()
                .eq(InternApply::getStudentId, userId)
                .eq(InternApply::getStatus, 3)); // 3: Interning
        if (activeApply == null) {
            throw new IllegalArgumentException("您当前没有进行中的实习，无法申请请假");
        }

        // 2. Validate dates
        if (dto.getEndTime().isBefore(dto.getStartTime())) {
            throw new IllegalArgumentException("结束时间不能早于开始时间");
        }

        // 3. Create Leave Request
        InternLeave leave = new InternLeave();
        leave.setApplyId(activeApply.getId());
        leave.setStudentId(userId);
        leave.setType(dto.getType());
        leave.setStartTime(dto.getStartTime());
        leave.setEndTime(dto.getEndTime());
        leave.setDays(dto.getDays());
        leave.setReason(dto.getReason());
        leave.setStatus(0); // Pending
        leave.setCreateTime(LocalDateTime.now());

        internLeaveMapper.insert(leave);
    }

    @Override
    public Page<InternLeave> getMyLeaves(Long userId, Integer page, Integer size) {
        return internLeaveMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<InternLeave>()
                .eq(InternLeave::getStudentId, userId)
                .orderByDesc(InternLeave::getCreateTime));
    }

    @Override
    public Page<InternLeave> getPendingLeaves(Integer page, Integer size) {
        return internLeaveMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<InternLeave>()
                .eq(InternLeave::getStatus, 0) // Pending
                .orderByDesc(InternLeave::getCreateTime));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditLeave(Long leaveId, Integer status, String auditReason) {
        InternLeave leave = internLeaveMapper.selectById(leaveId);
        if (leave == null) {
            throw new IllegalArgumentException("请假申请不存在");
        }
        if (leave.getStatus() != 0) {
            throw new IllegalArgumentException("该申请已处理");
        }

        leave.setStatus(status);
        leave.setAuditReason(auditReason);
        leave.setAuditTime(LocalDateTime.now());

        internLeaveMapper.updateById(leave);
    }
}
