package com.xmy.studentwork.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.entity.InternApply;
import com.xmy.studentwork.entity.InternChange;
import com.xmy.studentwork.entity.dto.InternChangeDTO;
import com.xmy.studentwork.mapper.InternApplyMapper;
import com.xmy.studentwork.mapper.InternChangeMapper;
import com.xmy.studentwork.service.InternChangeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class InternChangeServiceImpl implements InternChangeService {

    private final InternChangeMapper internChangeMapper;
    private final InternApplyMapper internApplyMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitChange(Long userId, InternChangeDTO dto) {
        // 1. 检查是否在实习中
        InternApply activeApply = internApplyMapper.selectOne(new LambdaQueryWrapper<InternApply>()
                .eq(InternApply::getStudentId, userId)
                .eq(InternApply::getStatus, 3)); // 3:实习中
        if (activeApply == null) {
            throw new IllegalArgumentException("您当前没有进行中的实习，无法申请变更");
        }

        // 2. 检查是否有未审核的变更申请
        Long count = internChangeMapper.selectCount(new LambdaQueryWrapper<InternChange>()
                .eq(InternChange::getStudentId, userId)
                .eq(InternChange::getStatus, 0)); // 0:审核中
        if (count > 0) {
            throw new IllegalArgumentException("您已有正在审核中的变更申请，请勿重复提交");
        }

        // 3. 创建变更申请
        InternChange change = new InternChange();
        change.setApplyId(activeApply.getId());
        change.setStudentId(userId);
        change.setNewCompany(dto.getNewCompany());
        change.setNewPosition(dto.getNewPosition());
        change.setNewContact(dto.getNewContact());
        change.setNewPhone(dto.getNewPhone());
        change.setReason(dto.getReason());
        change.setStatus(0); // 审核中
        change.setCreateTime(LocalDateTime.now());

        internChangeMapper.insert(change);
    }

    @Override
    public Page<InternChange> getMyChanges(Long userId, Integer page, Integer size) {
        return internChangeMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<InternChange>()
                .eq(InternChange::getStudentId, userId)
                .orderByDesc(InternChange::getCreateTime));
    }

    @Override
    public Page<InternChange> getPendingChanges(Integer page, Integer size) {
        return internChangeMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<InternChange>()
                .eq(InternChange::getStatus, 0) // 只查待审核
                .orderByDesc(InternChange::getCreateTime));
    }

    private final com.xmy.studentwork.service.MessageService messageService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditChange(Long changeId, Integer status, String auditReason) {
        InternChange change = internChangeMapper.selectById(changeId);
        if (change == null) {
            throw new IllegalArgumentException("变更申请不存在");
        }
        if (change.getStatus() != 0) {
            throw new IllegalArgumentException("该申请已处理");
        }

        // 更新变更申请状态
        change.setStatus(status);
        change.setAuditReason(auditReason);
        change.setAuditTime(LocalDateTime.now());
        internChangeMapper.updateById(change);

        // 如果通过，自动更新主实习记录
        if (status == 1) {
            InternApply apply = internApplyMapper.selectById(change.getApplyId());
            if (apply != null) {
                apply.setCompanyName(change.getNewCompany());
                apply.setPositionName(change.getNewPosition());
                if (change.getNewContact() != null)
                    apply.setContactPerson(change.getNewContact());
                if (change.getNewPhone() != null)
                    apply.setContactPhone(change.getNewPhone());
                internApplyMapper.updateById(apply);
            }
        }

        // 发送通知
        String title = "实习变更审核通知";
        String content = "您的实习变更申请已被审核，结果：" + (status == 1 ? "通过" : "驳回");
        if (auditReason != null && !auditReason.isBlank()) {
            content += "，原因：" + auditReason;
        }
        messageService.send(change.getStudentId(), title, content);
    }
}
