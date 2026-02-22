package com.xmy.studentwork.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.entity.InternJob;
import com.xmy.studentwork.entity.dto.InternJobDTO;
import com.xmy.studentwork.entity.dto.AuditDTO;
import com.xmy.studentwork.mapper.InternJobMapper;
import com.xmy.studentwork.service.InternJobService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InternJobServiceImpl implements InternJobService {

    private final InternJobMapper internJobMapper;
    private final com.xmy.studentwork.mapper.UserMapper userMapper;
    private final com.xmy.studentwork.mapper.RoleMapper roleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishJob(Long userId, InternJobDTO dto) {
        InternJob job = BeanUtil.copyProperties(dto, InternJob.class);
        job.setAppliedCount(0);
        job.setStatus(1); // 默认招聘中

        // 如果是企业用户(ROLE_COMPANY)，自动填充企业名称
        com.xmy.studentwork.entity.User user = userMapper.selectById(userId);
        if (user != null && "ROLE_COMPANY".equals(getRoleCode(user.getRoleId()))) {
            if (StrUtil.isNotBlank(user.getRealName())) {
                job.setCompanyName(user.getRealName());
            }
        }
        internJobMapper.insert(job);
    }

    private String getRoleCode(Long roleId) {
        if (roleId == null) {
            return null;
        }
        com.xmy.studentwork.entity.Role role = roleMapper.selectById(roleId);
        return role != null ? role.getCode() : null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateJob(InternJobDTO dto) {
        if (dto.getId() == null) {
            throw new IllegalArgumentException("岗位ID不能为空");
        }
        InternJob job = internJobMapper.selectById(dto.getId());
        if (job == null)
            throw new IllegalArgumentException("岗位不存在");

        BeanUtil.copyProperties(dto, job);
        internJobMapper.updateById(job);
    }

    @Override
    public void deleteJob(Long id) {
        internJobMapper.deleteById(id);
    }

    @Override
    public Page<InternJob> getAdminJobList(Integer page, Integer size, String name, Long userId) {
        Page<InternJob> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<InternJob> wrapper = new LambdaQueryWrapper<>();

        com.xmy.studentwork.entity.User user = userMapper.selectById(userId);
        if (user != null) {
            String roleCode = getRoleCode(user.getRoleId());
            if ("ROLE_COMPANY".equals(roleCode)) {
                wrapper.eq(InternJob::getCompanyName, user.getRealName());
            }
        }

        if (StrUtil.isNotBlank(name)) {
            wrapper.and(w -> w.like(InternJob::getJobName, name).or().like(InternJob::getCompanyName, name));
        }
        wrapper.orderByDesc(InternJob::getCreateTime);
        return internJobMapper.selectPage(pageInfo, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        InternJob job = internJobMapper.selectById(id);
        if (job != null) {
            job.setStatus(status);
            internJobMapper.updateById(job);
        }
    }

    @Override
    public Page<InternJob> getJobPage(Integer page, Integer size, String keyword, Integer status) {
        Page<InternJob> pageInfo = new Page<>(page, size);
        LambdaQueryWrapper<InternJob> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(InternJob::getJobName, keyword)
                    .or()
                    .like(InternJob::getCompanyName, keyword));
        }
        if (status != null) {
            wrapper.eq(InternJob::getStatus, status);
        }

        wrapper.orderByDesc(InternJob::getCreateTime);
        return internJobMapper.selectPage(pageInfo, wrapper);
    }

    @Override
    public InternJob getJobDetail(Long id) {
        return internJobMapper.selectById(id);
    }

    @Override
    public void auditJob(AuditDTO dto) {
        updateStatus(dto.getId(), dto.getStatus());
    }
}
