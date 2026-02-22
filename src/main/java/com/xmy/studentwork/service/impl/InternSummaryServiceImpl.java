package com.xmy.studentwork.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xmy.studentwork.entity.InternApply;
import com.xmy.studentwork.entity.InternSummary;
import com.xmy.studentwork.entity.dto.InternSummaryDTO;
import com.xmy.studentwork.mapper.InternApplyMapper;
import com.xmy.studentwork.mapper.InternSummaryMapper;
import com.xmy.studentwork.service.InternSummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InternSummaryServiceImpl implements InternSummaryService {

    private final InternSummaryMapper internSummaryMapper;
    private final InternApplyMapper internApplyMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitSummary(Long userId, InternSummaryDTO dto) {
        // 1. 校验实习申请
        InternApply apply = internApplyMapper.selectById(dto.getApplyId());
        if (apply == null) {
            throw new IllegalArgumentException("实习申请不存在");
        }
        if (!apply.getStudentId().equals(userId)) {
            throw new IllegalArgumentException("只能提交自己的实习总结");
        }

        // 只有实习中(3)可以提交总结
        if (apply.getStatus() != 3) {
            throw new IllegalArgumentException("只有【实习中】状态才能提交实习总结");
        }

        // 2. 检查是否已经提交过
        Long count = internSummaryMapper.selectCount(new LambdaQueryWrapper<InternSummary>()
                .eq(InternSummary::getApplyId, dto.getApplyId()));
        if (count > 0) {
            throw new IllegalArgumentException("该实习申请已经提交过总结，请勿重复提交");
        }

        // 3. 保存总结
        InternSummary summary = BeanUtil.copyProperties(dto, InternSummary.class);
        summary.setStudentId(userId);

        internSummaryMapper.insert(summary);
    }

    @Override
    public InternSummary getSummaryByApplyId(Long applyId) {
        return internSummaryMapper.selectOne(new LambdaQueryWrapper<InternSummary>()
                .eq(InternSummary::getApplyId, applyId));
    }
}
