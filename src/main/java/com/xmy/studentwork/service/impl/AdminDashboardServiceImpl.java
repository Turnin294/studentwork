package com.xmy.studentwork.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xmy.studentwork.entity.InternApply;
import com.xmy.studentwork.entity.InternReport;
import com.xmy.studentwork.entity.User;
import com.xmy.studentwork.entity.vo.AdminDashboardVO;
import com.xmy.studentwork.entity.vo.ChartVO;
import com.xmy.studentwork.entity.vo.DashboardChartsVO;
import com.xmy.studentwork.mapper.InternApplyMapper;
import com.xmy.studentwork.mapper.InternReportMapper;
import com.xmy.studentwork.mapper.UserMapper;
import com.xmy.studentwork.service.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private final UserMapper userMapper;
    private final InternApplyMapper internApplyMapper;
    private final InternReportMapper internReportMapper;

    @Override
    public AdminDashboardVO getStats() {
        // 1. 全校学生总数 (roleId=2)
        Long totalStudentCount = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getRoleId, 2));

        // 2. 当前实习中人数 (intern_apply 中 status=3 的去重学生数)
        List<InternApply> interningList = internApplyMapper.selectList(new LambdaQueryWrapper<InternApply>()
                .eq(InternApply::getStatus, 3)
                .select(InternApply::getStudentId));
        long interningCount = interningList.stream()
                .map(InternApply::getStudentId)
                .distinct()
                .count();

        // 3. 合作企业数 (roleId=4 的账号数)
        Long companyCount = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getRoleId, 4));

        // 4. 累计周报数
        Long totalReportCount = internReportMapper.selectCount(new LambdaQueryWrapper<InternReport>());

        return AdminDashboardVO.builder()
                .totalStudentCount(totalStudentCount)
                .interningCount(interningCount)
                .companyCount(companyCount)
                .totalReportCount(totalReportCount)
                .build();
    }

    @Override
    public DashboardChartsVO getCharts() {
        // ===== 饼图：各学院实习人人数分布 =====
        // 先查所有 status=3 的学生ID
        List<InternApply> interningList = internApplyMapper.selectList(new LambdaQueryWrapper<InternApply>()
                .eq(InternApply::getStatus, 3)
                .select(InternApply::getStudentId));
        Set<Long> interningStudentIds = interningList.stream()
                .map(InternApply::getStudentId)
                .collect(Collectors.toSet());

        // 按学院分组统计
        Map<String, Long> collegeCountMap = new LinkedHashMap<>();
        if (!interningStudentIds.isEmpty()) {
            List<User> students = userMapper.selectList(new LambdaQueryWrapper<User>()
                    .in(User::getId, interningStudentIds)
                    .select(User::getId, User::getCollegeName));
            collegeCountMap = students.stream()
                    .collect(Collectors.groupingBy(
                            u -> u.getCollegeName() != null ? u.getCollegeName() : "未填学院",
                            LinkedHashMap::new,
                            Collectors.counting()));
        }
        // 如果没有数据，也至少返回空的
        ChartVO distributionChart = ChartVO.builder()
                .title("各学院顶岗实习人数分布")
                .xData(new ArrayList<>(collegeCountMap.keySet()))
                .yData(new ArrayList<>(collegeCountMap.values()))
                .build();

        // ===== 柱状图：近5周周报提交量 =====
        List<String> weekLabels = new ArrayList<>();
        List<Object> weekCounts = new ArrayList<>();
        LocalDate today = LocalDate.now();
        // 往前推5周
        for (int i = 4; i >= 0; i--) {
            LocalDate weekStart = today.minusWeeks(i).with(java.time.DayOfWeek.MONDAY);
            LocalDate weekEnd = weekStart.plusDays(6);
            LocalDateTime start = weekStart.atStartOfDay();
            LocalDateTime end = weekEnd.atTime(LocalTime.MAX);

            Long count = internReportMapper.selectCount(new LambdaQueryWrapper<InternReport>()
                    .ge(InternReport::getCreateTime, start)
                    .le(InternReport::getCreateTime, end));

            weekLabels.add(weekStart.getMonthValue() + "/" + weekStart.getDayOfMonth() + "-" +
                    weekEnd.getMonthValue() + "/" + weekEnd.getDayOfMonth());
            weekCounts.add(count);
        }
        ChartVO trendChart = ChartVO.builder()
                .title("近五周全校周报提交量")
                .xData(weekLabels)
                .yData(weekCounts)
                .build();

        return DashboardChartsVO.builder()
                .trendChart(trendChart)
                .distributionChart(distributionChart)
                .build();
    }
}
