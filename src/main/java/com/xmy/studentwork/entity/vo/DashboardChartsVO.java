package com.xmy.studentwork.entity.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardChartsVO {
    private ChartVO trendChart; // 趋势图
    private ChartVO distributionChart; // 分布图
}
