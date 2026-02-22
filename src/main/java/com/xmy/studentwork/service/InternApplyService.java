package com.xmy.studentwork.service;

import com.xmy.studentwork.entity.InternApply;
import com.xmy.studentwork.entity.dto.InternApplyDTO;

import java.util.List;

public interface InternApplyService {

    /**
     * 提交申请
     * 
     * @param userId 当前学生ID
     * @param dto    申请信息
     */
    void submitApply(Long userId, InternApplyDTO dto);

    /**
     * 获取我的申请记录
     * 
     * @param userId 当前学生ID
     * @return 申请列表
     */
    List<InternApply> getMyApplyList(Long userId);

    /**
     * 教师端：获取所有申请列表
     * (企业端共用此接口，根据userId过滤)
     * 
     * @param userId 当前用户ID
     * @return VO列表
     */
    List<com.xmy.studentwork.entity.vo.InternApplyVO> getTeacherApplyList(Long userId);

    /**
     * 教师端：导出申请
     */
    void exportTeacherApplyList(Long userId, jakarta.servlet.http.HttpServletResponse response)
            throws java.io.IOException;

    /**
     * 教师端：审批
     * 
     * @param id     申请ID
     * @param status 状态
     */
    /**
     * 教师端：审批
     * 
     * @param id     申请ID
     * @param status 状态
     */
    void auditApply(Long id, Integer status);

    void auditApply(Long userId, com.xmy.studentwork.entity.dto.AuditDTO dto);

    /**
     * 教师端：评分
     */
    void evaluateApply(com.xmy.studentwork.entity.dto.EvaluateDTO dto);

    /**
     * 企业端：评分
     */
    void evaluateByCompany(com.xmy.studentwork.entity.dto.EvaluateDTO dto);

    /**
     * 获取申请详情
     * 
     * @param id 申请ID
     * @return 申请实体
     */
    InternApply getApplyDetail(Long id);

    /**
     * 修改申请 (仅限 0:申请中, 2:驳回)
     * 
     * @param userId 当前用户ID (鉴权用)
     * @param id     申请ID
     * @param dto    修改内容
     */
    void updateApply(Long userId, Long id, com.xmy.studentwork.entity.dto.InternApplyDTO dto);

    /**
     * 删除申请 (仅限 0:申请中, 2:驳回)
     * 
     * @param userId 当前用户ID (鉴权用)
     * @param id     申请ID
     */
    void removeApply(Long userId, Long id);

    /**
     * 学生：申请指定岗位 (校内选岗)
     */
    void submitJobApply(Long userId, com.xmy.studentwork.entity.dto.JobApplyDTO dto);

    /**
     * 教师端：获取仪表盘统计数据 (数字)
     */
    com.xmy.studentwork.entity.vo.TeacherDashboardVO getTeacherDashboardStats();

    /**
     * 教师端：获取仪表盘图表数据
     */
    com.xmy.studentwork.entity.vo.DashboardChartsVO getTeacherDashboardCharts();

    /**
     * 企业端：获取仪表盘图表数据
     * 
     * @param userId 企业用户ID (用于匹配公司名)
     */
    com.xmy.studentwork.entity.vo.DashboardChartsVO getCompanyDashboardCharts(Long userId);
}
