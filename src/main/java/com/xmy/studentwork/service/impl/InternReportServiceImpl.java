package com.xmy.studentwork.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xmy.studentwork.entity.InternApply;
import com.xmy.studentwork.entity.InternReport;
import com.xmy.studentwork.entity.User;
import com.xmy.studentwork.entity.dto.InternReportDTO;
import com.xmy.studentwork.entity.vo.InternReportVO;
import com.xmy.studentwork.mapper.InternApplyMapper;
import com.xmy.studentwork.mapper.InternReportMapper;
import com.xmy.studentwork.mapper.UserMapper;
import com.xmy.studentwork.service.InternReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InternReportServiceImpl implements InternReportService {

    private final InternReportMapper internReportMapper;
    private final InternApplyMapper internApplyMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitReport(Long userId, InternReportDTO dto) {
        // 1. 校验实习申请状态
        InternApply apply = internApplyMapper.selectById(dto.getApplyId());
        if (apply == null) {
            throw new IllegalArgumentException("实习申请不存在");
        }
        if (!apply.getStudentId().equals(userId)) {
            throw new IllegalArgumentException("只能提交自己的实习周报");
        }
        // status: 1(通过), 3(实习中) 可写周报
        if (apply.getStatus() != 1 && apply.getStatus() != 3) {
            throw new IllegalArgumentException("当前实习状态不可提交周报");
        }

        // 2. 保存周报
        InternReport report = BeanUtil.copyProperties(dto, InternReport.class);
        report.setStudentId(userId);

        internReportMapper.insert(report);

        // 可选：如果这是第一份周报，自动把实习申请状态改为 3(实习中)
        if (apply.getStatus() == 1) {
            apply.setStatus(3);
            internApplyMapper.updateById(apply);
        }
    }

    @Override
    public List<InternReport> getMyReports(Long userId) {
        return internReportMapper.selectList(new LambdaQueryWrapper<InternReport>()
                .eq(InternReport::getStudentId, userId)
                .orderByDesc(InternReport::getCreateTime));
    }

    @Override
    public List<InternReportVO> getTeacherReports() {
        // 1. 查所有周报
        List<InternReport> list = internReportMapper.selectList(new LambdaQueryWrapper<InternReport>()
                .orderByDesc(InternReport::getCreateTime));

        if (list.isEmpty()) {
            return java.util.Collections.emptyList();
        }

        // 2. 收集 Student ID
        List<Long> studentIds = list.stream().map(InternReport::getStudentId).distinct().toList();

        // 3. 查 User Info
        Map<Long, User> userMap = userMapper.selectBatchIds(studentIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        // 3.5 收集 Apply ID 并查 Apply Info
        List<Long> applyIds = list.stream().map(InternReport::getApplyId).filter(java.util.Objects::nonNull).distinct()
                .toList();
        Map<Long, InternApply> tempApplyMap = new java.util.HashMap<>();
        if (!applyIds.isEmpty()) {
            tempApplyMap = internApplyMapper.selectBatchIds(applyIds).stream()
                    .collect(Collectors.toMap(InternApply::getId, a -> a));
        }
        final Map<Long, InternApply> applyMap = tempApplyMap;

        // 4. 组装 VO
        return list.stream().map(report -> {
            InternReportVO vo = BeanUtil.copyProperties(report, InternReportVO.class);
            User user = userMap.get(report.getStudentId());
            if (user != null) {
                vo.setStudentName(user.getRealName());
            }
            InternApply apply = applyMap.get(report.getApplyId());
            if (apply != null) {
                vo.setCompanyName(apply.getCompanyName());
                vo.setPositionName(apply.getPositionName());
            }
            return vo;
        }).toList();
    }

    @Override
    public InternReport getReportDetail(Long userId, Long id) {
        InternReport report = internReportMapper.selectById(id);
        if (report == null) {
            throw new IllegalArgumentException("周报不存在");
        }
        if (!report.getStudentId().equals(userId)) {
            throw new IllegalArgumentException("无权查看他人周报");
        }
        return report;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateReport(Long userId, Long id, InternReportDTO dto) {
        InternReport report = internReportMapper.selectById(id);
        if (report == null) {
            throw new IllegalArgumentException("周报不存在");
        }
        if (!report.getStudentId().equals(userId)) {
            throw new IllegalArgumentException("无权操作他人周报");
        }
        BeanUtil.copyProperties(dto, report);
        internReportMapper.updateById(report);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeReport(Long userId, Long id) {
        InternReport report = internReportMapper.selectById(id);
        if (report == null) {
            throw new IllegalArgumentException("周报不存在");
        }
        if (!report.getStudentId().equals(userId)) {
            throw new IllegalArgumentException("无权操作他人周报");
        }
        internReportMapper.deleteById(id);
    }

    @Override
    public void exportTeacherReportList(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        // 1. 查所有周报
        List<InternReport> list = internReportMapper.selectList(new LambdaQueryWrapper<InternReport>()
                .orderByDesc(InternReport::getCreateTime));

        List<com.xmy.studentwork.entity.excel.ReportExportVO> exportList = buildReportExportList(list);
        writeReportExcel(response, "周报记录_", "周报列表", exportList);
    }

    @Override
    public void exportMyReportList(Long userId, jakarta.servlet.http.HttpServletResponse response)
            throws java.io.IOException {
        List<InternReport> list = internReportMapper.selectList(new LambdaQueryWrapper<InternReport>()
                .eq(InternReport::getStudentId, userId)
                .orderByDesc(InternReport::getCreateTime));

        List<com.xmy.studentwork.entity.excel.ReportExportVO> exportList = buildReportExportList(list);
        writeReportExcel(response, "我的周报_", "我的周报", exportList);
    }

    private List<com.xmy.studentwork.entity.excel.ReportExportVO> buildReportExportList(List<InternReport> list) {
        if (list.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        // 2. 准备关联数据
        List<Long> studentIds = list.stream().map(InternReport::getStudentId).distinct().toList();
        Map<Long, User> userMap = userMapper.selectBatchIds(studentIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        List<Long> applyIds = list.stream().map(InternReport::getApplyId).filter(java.util.Objects::nonNull).distinct()
                .toList();
        Map<Long, InternApply> applyMap = new java.util.HashMap<>();
        if (!applyIds.isEmpty()) {
            applyMap = internApplyMapper.selectBatchIds(applyIds).stream()
                    .collect(Collectors.toMap(InternApply::getId, a -> a));
        }
        final Map<Long, InternApply> finalApplyMap = applyMap;

        // 3. 转换 ExportVO
        List<com.xmy.studentwork.entity.excel.ReportExportVO> exportList = list.stream().map(report -> {
            com.xmy.studentwork.entity.excel.ReportExportVO vo = new com.xmy.studentwork.entity.excel.ReportExportVO();
            BeanUtil.copyProperties(report, vo);

            User user = userMap.get(report.getStudentId());
            if (user != null) {
                vo.setStudentName(user.getRealName());
                vo.setStudentNo(user.getUsername());
            }

            InternApply apply = finalApplyMap.get(report.getApplyId());
            if (apply != null) {
                vo.setCompanyName(apply.getCompanyName());
            }

            return vo;
        }).toList();
        return exportList;
    }

    private void writeReportExcel(jakarta.servlet.http.HttpServletResponse response, String filePrefix, String sheetName,
            List<com.xmy.studentwork.entity.excel.ReportExportVO> exportList) throws java.io.IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = java.net.URLEncoder.encode(filePrefix + System.currentTimeMillis(), "UTF-8").replaceAll("\\+",
                "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        com.alibaba.excel.EasyExcel
                .write(response.getOutputStream(), com.xmy.studentwork.entity.excel.ReportExportVO.class)
                .sheet(sheetName)
                .doWrite(exportList);
    }

    @jakarta.annotation.Resource
    private com.xmy.studentwork.service.MessageService messageService;

    @Override
    public void remindReport() {
        // 查找所有正在实习中，或导师已批准但还未发过第一篇周报的学生
        List<InternApply> interningList = internApplyMapper.selectList(new LambdaQueryWrapper<InternApply>()
                .in(InternApply::getStatus, java.util.Arrays.asList(1, 3))); // 1:导师通过, 3:实习中

        if (interningList.isEmpty()) {
            return;
        }

        java.time.LocalDateTime sevenDaysAgo = java.time.LocalDateTime.now().minusDays(7);

        for (InternApply apply : interningList) {
            // 检查该学生最近7天内是否交过周报
            Long recentReportCount = internReportMapper.selectCount(new LambdaQueryWrapper<InternReport>()
                    .eq(InternReport::getStudentId, apply.getStudentId())
                    .ge(InternReport::getCreateTime, sevenDaysAgo));

            // 如果没交过，才催
            if (recentReportCount == null || recentReportCount == 0) {
                messageService.send(apply.getStudentId(), "【系统通知】周报催缴提醒",
                        "同学你好，您在 [" + apply.getCompanyName() + "] 的实习正在进行中。系统检测到您最近7天未提交实习周报，请尽快补交，以免影响最终实习成绩！");
            }
        }
    }
}
