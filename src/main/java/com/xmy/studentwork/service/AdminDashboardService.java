package com.xmy.studentwork.service;

import com.xmy.studentwork.entity.vo.AdminDashboardVO;
import com.xmy.studentwork.entity.vo.DashboardChartsVO;

/**
 * 管理员端仪表盘统计
 */
public interface AdminDashboardService {

    /**
     * 获取管理员端统计卡片数据
     */
    AdminDashboardVO getStats();

    /**
     * 获取管理员端图表数据（学院分布 + 周报提交趋势）
     */
    DashboardChartsVO getCharts();
}
