package com.xmy.studentwork.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xmy.studentwork.entity.InternAgreement;
import com.xmy.studentwork.entity.InternApply;
import com.xmy.studentwork.entity.User;
import com.xmy.studentwork.mapper.InternAgreementMapper;
import com.xmy.studentwork.mapper.InternApplyMapper;
import com.xmy.studentwork.mapper.UserMapper;
import com.xmy.studentwork.service.InternAgreementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.xmy.studentwork.entity.dto.AuditDTO;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InternAgreementServiceImpl implements InternAgreementService {

    private final InternAgreementMapper agreementMapper;
    private final InternApplyMapper applyMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(Long userId, String fileUrl) {
        // 1. 检查是否有进行中的实习
        InternApply apply = applyMapper.selectOne(new LambdaQueryWrapper<InternApply>()
                .eq(InternApply::getStudentId, userId)
                .eq(InternApply::getStatus, 3)); // 实习中

        if (apply == null) {
            throw new IllegalArgumentException("您当前没有进行中的实习，无法提交三方协议");
        }

        // 2. 检查是否已经提交过 (防止重复提交)
        Long count = agreementMapper.selectCount(new LambdaQueryWrapper<InternAgreement>()
                .eq(InternAgreement::getStudentId, userId)
                .in(InternAgreement::getStatus, 0, 1, 2)); // 待确认/待审核/通过
        if (count > 0) {
            throw new IllegalArgumentException("您已提交过三方协议，请勿重复提交");
        }

        // 3. 创建记录
        InternAgreement agreement = new InternAgreement();
        agreement.setApplyId(apply.getId());
        agreement.setStudentId(userId);
        agreement.setCompanyName(apply.getCompanyName());
        agreement.setFileUrl(fileUrl);
        agreement.setStatus(0); // 待企业确认

        agreementMapper.insert(agreement);
    }

    private final com.xmy.studentwork.service.MessageService messageService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long userId, Long id) {
        InternAgreement agreement = agreementMapper.selectById(id);
        if (agreement == null) {
            throw new IllegalArgumentException("协议不存在");
        }

        // 校验企业权限: 必须是该企业员工
        // 这里需要 user.realName == agreement.companyName
        User user = userMapper.selectById(userId);
        if (user == null || !agreement.getCompanyName().equals(user.getRealName())) {
            throw new IllegalArgumentException("无权操作该协议");
        }

        if (agreement.getStatus() != 0) {
            throw new IllegalArgumentException("当前状态不可操作");
        }

        agreement.setStatus(1); // 待学校审核
        agreementMapper.updateById(agreement);

        // 通知学生
        messageService.send(agreement.getStudentId(), "三方协议更新",
                "您的三方协议已被企业 [" + agreement.getCompanyName() + "] 确认，请等待学校审核。");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long id, Integer status, String remark) {
        InternAgreement agreement = agreementMapper.selectById(id);
        if (agreement == null) {
            throw new IllegalArgumentException("协议不存在");
        }

        // 仅处理状态 1 (待学校审核)
        if (agreement.getStatus() != 1) {
            throw new IllegalArgumentException("当前状态不可审核(需企业先确认)");
        }

        agreement.setStatus(status);
        agreement.setRemark(remark);
        agreementMapper.updateById(agreement);

        // 通知学生
        String resultStr = status == 2 ? "通过" : "驳回";
        String content = "您的三方协议学校审核已完成，结果：" + resultStr;
        if (remark != null && !remark.isBlank()) {
            content += "，备注：" + remark;
        }
        messageService.send(agreement.getStudentId(), "三方协议审核通知", content);
    }

    @Override
    public void audit(AuditDTO dto) {
        // AuditDTO usually has id and status. Remark is optional?
        // Assuming AuditDTO doesn't have remark, or checking if AuditDTO has remark
        // field.
        // Wait, AuditDTO defined in Step 2313 only has id and status.
        // So remark is null.
        audit(dto.getId(), dto.getStatus(), null);
    }

    @Override
    public List<InternAgreement> list(Long userId, String role) {
        System.out.println("============= DEBUG AGREEMENT LIST START =============");
        System.out.println("UserId: " + userId + ", Role: " + role);

        LambdaQueryWrapper<InternAgreement> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(InternAgreement::getCreateTime);

        if ("ROLE_STUDENT".equals(role)) {
            wrapper.eq(InternAgreement::getStudentId, userId);
        } else if ("ROLE_COMPANY".equals(role)) {
            User user = userMapper.selectById(userId);
            System.out.println("Company User: " + (user == null ? "NULL" : user));
            if (user != null) {
                String companyName = user.getRealName();
                System.out.println("Filter CompanyName: '" + companyName + "'");
                // 查公司名下的所有协议
                wrapper.eq(InternAgreement::getCompanyName, companyName);
            }
        } else if ("ROLE_TEACHER".equals(role)) {
            // 老师看所有
        }

        List<InternAgreement> list = agreementMapper.selectList(wrapper);

        // 填充学生姓名
        if (!list.isEmpty()) {
            List<Long> studentIds = list.stream().map(InternAgreement::getStudentId).distinct().toList();
            if (!studentIds.isEmpty()) {
                List<User> students = userMapper.selectBatchIds(studentIds);
                java.util.Map<Long, String> nameMap = students.stream()
                        .collect(java.util.stream.Collectors.toMap(User::getId, User::getRealName));
                list.forEach(item -> item.setStudentName(nameMap.get(item.getStudentId())));
            }
        }

        System.out.println("Result Count: " + list.size());
        return list;
    }
}
