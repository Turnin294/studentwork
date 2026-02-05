package com.xmy.studentwork.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xmy.studentwork.entity.InternApply;
import com.xmy.studentwork.entity.User;
import com.xmy.studentwork.entity.dto.InternApplyDTO;
import com.xmy.studentwork.mapper.InternApplyMapper;
import com.xmy.studentwork.mapper.InternJobMapper;
import com.xmy.studentwork.mapper.UserMapper;
import com.xmy.studentwork.service.InternApplyService;
import com.xmy.studentwork.service.InternJobService;
import com.xmy.studentwork.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InternApplyServiceImpl implements InternApplyService {

    private final InternApplyMapper internApplyMapper;
    private final UserMapper userMapper;
    private final com.xmy.studentwork.mapper.InternJobMapper internJobMapper;
    private final MessageService messageService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitApply(Long userId, InternApplyDTO dto) {
        // 校验当前学生是否已经有进行中的实习
        Long count = internApplyMapper.selectCount(new LambdaQueryWrapper<InternApply>()
                .eq(InternApply::getStudentId, userId)
                .in(InternApply::getStatus, 1, 3)); // 1:导师通过, 3:实习中
        if (count > 0) {
            throw new IllegalArgumentException("您已有进行中或已通过的实习申请，无需重复申请");
        }

        InternApply internApply = BeanUtil.copyProperties(dto, InternApply.class);
        internApply.setStudentId(userId);
        internApply.setStatus(0); // 默认申请中

        internApplyMapper.insert(internApply);
    }

    @Override
    public List<InternApply> getMyApplyList(Long userId) {
        return internApplyMapper.selectList(new LambdaQueryWrapper<InternApply>()
                .eq(InternApply::getStudentId, userId)
                .orderByDesc(InternApply::getCreateTime));
    }

    @Override
    public List<com.xmy.studentwork.entity.vo.InternApplyVO> getTeacherApplyList() {
        // 1. 查所有申请
        List<InternApply> list = internApplyMapper.selectList(new LambdaQueryWrapper<InternApply>()
                .orderByDesc(InternApply::getCreateTime));

        if (list.isEmpty()) {
            return java.util.Collections.emptyList();
        }

        // 2. 收集学生ID
        List<Long> studentIds = list.stream().map(InternApply::getStudentId).distinct().toList();

        // 3. 查用户信息
        Map<Long, User> userMap = userMapper.selectBatchIds(studentIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        // 4. 组装 VO
        return list.stream().map(apply -> {
            com.xmy.studentwork.entity.vo.InternApplyVO vo = BeanUtil.copyProperties(apply,
                    com.xmy.studentwork.entity.vo.InternApplyVO.class);
            User user = userMap.get(apply.getStudentId());
            if (user != null) {
                vo.setStudentName(user.getRealName());
                vo.setStudentNo(user.getUsername());
            }
            return vo;
        }).toList();
    }

    @Override
    public void exportTeacherApplyList(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        List<com.xmy.studentwork.entity.vo.InternApplyVO> voList = getTeacherApplyList();

        List<com.xmy.studentwork.entity.excel.InternApplyExportVO> exportList = voList.stream().map(vo -> {
            com.xmy.studentwork.entity.excel.InternApplyExportVO export = new com.xmy.studentwork.entity.excel.InternApplyExportVO();
            BeanUtil.copyProperties(vo, export);
            // 状态转换
            export.setStatusStr(getStatusText(vo.getStatus()));
            // 时间转换 (Date to Date, EasyExcel auto format)
            if (vo.getCreateTime() != null) {
                export.setCreateTime(java.sql.Timestamp.valueOf(vo.getCreateTime()));
            }
            return export;
        }).toList();

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = java.net.URLEncoder.encode("实习申请表_" + System.currentTimeMillis(), "UTF-8").replaceAll("\\+",
                "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=" + fileName + ".xlsx");

        // 写入流
        com.alibaba.excel.EasyExcel
                .write(response.getOutputStream(), com.xmy.studentwork.entity.excel.InternApplyExportVO.class)
                .sheet("申请列表")
                .doWrite(exportList);
    }

    private String getStatusText(Integer status) {
        if (status == null)
            return "未知";
        return switch (status) {
            case 0 -> "申请中";
            case 1 -> "导师通过";
            case 2 -> "驳回";
            case 3 -> "实习中";
            case 4 -> "已结束";
            default -> "未知";
        };
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditApply(Long id, Integer status) {
        if (status != 1 && status != 2) {
            throw new IllegalArgumentException("状态不合法");
        }
        InternApply apply = internApplyMapper.selectById(id);
        if (apply == null) {
            throw new IllegalArgumentException("申请记录不存在");
        }
        apply.setStatus(status);
        internApplyMapper.updateById(apply);

        // 如果有关联岗位且申请通过，更新岗位已招聘人数 (已在申请时+1，此处无需操作)
        // 但如果被驳回 (status=2)，是否需要释放名额？通常是的。
        if (status == 2 && apply.getJobId() != null) {
            com.xmy.studentwork.entity.InternJob job = internJobMapper.selectById(apply.getJobId());
            if (job != null) {
                job.setAppliedCount(job.getAppliedCount() - 1);
                internJobMapper.updateById(job);
            }
        }

        // 发送系统消息
        String title = status == 1 ? "实习申请通过" : "实习申请被驳回";
        String content = "您的实习申请 [" + apply.getCompanyName() + " - " + apply.getPositionName() + "] 已被审核，结果："
                + (status == 1 ? "通过" : "驳回");
        messageService.send(apply.getStudentId(), title, content);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void evaluateApply(com.xmy.studentwork.entity.dto.EvaluateDTO dto) {
        InternApply apply = internApplyMapper.selectById(dto.getId());
        if (apply == null) {
            throw new IllegalArgumentException("申请不存在");
        }
        // 只有 实习中(3) 的状态可以评分，评分后变为 已结束(4)
        // 或者 已经结束(4) 的也可以修改分数
        if (apply.getStatus() != 3 && apply.getStatus() != 4) {
            throw new IllegalArgumentException("当前状态不可评分");
        }

        apply.setScore(dto.getScore());
        apply.setTeacherComment(dto.getTeacherComment());
        apply.setStatus(4); // 归档为已结束

        internApplyMapper.updateById(apply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void evaluateByCompany(com.xmy.studentwork.entity.dto.EvaluateDTO dto) {
        InternApply apply = internApplyMapper.selectById(dto.getId());
        if (apply == null) {
            throw new IllegalArgumentException("申请不存在");
        }
        // 企业评分不改变状态，仅记录分数
        if (apply.getStatus() != 3 && apply.getStatus() != 4) {
            throw new IllegalArgumentException("当前状态不可评分");
        }

        apply.setCompanyScore(dto.getScore());
        apply.setCompanyComment(dto.getTeacherComment()); // 复用 DTO 里的 comment 字段，前端传值时注意

        internApplyMapper.updateById(apply);
    }

    @Override
    public InternApply getApplyDetail(Long id) {
        return internApplyMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateApply(Long userId, Long id, InternApplyDTO dto) {
        InternApply apply = internApplyMapper.selectById(id);
        if (apply == null) {
            throw new IllegalArgumentException("申请不存在");
        }
        if (!apply.getStudentId().equals(userId)) {
            throw new IllegalArgumentException("无权操作他人的申请");
        }
        // 只能修改 0:申请中 和 2:驳回
        if (apply.getStatus() != 0 && apply.getStatus() != 2) {
            throw new IllegalArgumentException("当前状态不可修改");
        }

        BeanUtil.copyProperties(dto, apply);
        // 如果是驳回状态修改后，重置为 0:申请中，等待重新审核
        if (apply.getStatus() == 2) {
            apply.setStatus(0);
        }
        internApplyMapper.updateById(apply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeApply(Long userId, Long id) {
        InternApply apply = internApplyMapper.selectById(id);
        if (apply == null) {
            throw new IllegalArgumentException("申请不存在");
        }
        if (!apply.getStudentId().equals(userId)) {
            throw new IllegalArgumentException("无权操作他人的申请");
        }
        // 只能删除 0:申请中 和 2:驳回
        if (apply.getStatus() != 0 && apply.getStatus() != 2) {
            throw new IllegalArgumentException("当前状态不可删除");
        }
        internApplyMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitJobApply(Long userId, com.xmy.studentwork.entity.dto.JobApplyDTO dto) {
        // 1. 检查岗位
        com.xmy.studentwork.entity.InternJob job = internJobMapper.selectById(dto.getJobId());
        if (job == null || job.getStatus() != 1) {
            throw new IllegalArgumentException("岗位不存在或已停止招聘");
        }
        if (job.getDeadline() != null && job.getDeadline().isBefore(java.time.LocalDate.now())) {
            throw new IllegalArgumentException("该岗位报名已截止");
        }
        if (job.getAppliedCount() >= job.getTotalCount()) {
            throw new IllegalArgumentException("报名人数已满");
        }

        // 1.5 校验当前学生是否已经有进行中的实习
        Long count = internApplyMapper.selectCount(new LambdaQueryWrapper<InternApply>()
                .eq(InternApply::getStudentId, userId)
                .in(InternApply::getStatus, 1, 3)); // 1:导师通过, 3:实习中
        if (count > 0) {
            throw new IllegalArgumentException("您已有进行中或已通过的实习申请");
        }

        // 2. 创建申请记录
        InternApply apply = new InternApply();
        apply.setStudentId(userId);
        apply.setJobId(job.getId());
        apply.setCompanyName(job.getCompanyName()); // 自动填入
        apply.setPositionName(job.getJobName()); // 自动填入

        apply.setStartTime(dto.getStartTime());
        apply.setEndTime(dto.getEndTime());
        apply.setContactPerson(dto.getContactPerson());
        apply.setContactPhone(dto.getContactPhone());
        apply.setApplyReason(dto.getApplyReason());

        apply.setStatus(0); // 申请中

        internApplyMapper.insert(apply);

        // 3. 岗位报名数 +1
        job.setAppliedCount(job.getAppliedCount() + 1);
        internJobMapper.updateById(job);
    }

    @Override
    public com.xmy.studentwork.entity.vo.TeacherDashboardVO getTeacherDashboardStats() {
        // 1. 待审批 (status=0)
        Long pending = internApplyMapper
                .selectCount(new LambdaQueryWrapper<InternApply>().eq(InternApply::getStatus, 0));

        // 2. 实习中 (status=3)
        Long interning = internApplyMapper
                .selectCount(new LambdaQueryWrapper<InternApply>().eq(InternApply::getStatus, 3));

        // 3. 招聘中岗位 (status=1)
        Long activeJobs = internJobMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.xmy.studentwork.entity.InternJob>()
                        .eq(com.xmy.studentwork.entity.InternJob::getStatus, 1));

        // 4. 总申请数
        Long total = internApplyMapper.selectCount(null);

        return com.xmy.studentwork.entity.vo.TeacherDashboardVO.builder()
                .pendingApplyCount(pending)
                .interningCount(interning)
                .activeJobCount(activeJobs)
                .totalApplyCount(total)
                .build();
    }
}
