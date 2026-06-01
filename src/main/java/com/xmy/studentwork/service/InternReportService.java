package com.xmy.studentwork.service;

import com.xmy.studentwork.entity.InternReport;
import com.xmy.studentwork.entity.dto.InternReportDTO;
import com.xmy.studentwork.entity.vo.InternReportVO;

import java.util.List;

public interface InternReportService {

    /**
     * 提交周报
     */
    void submitReport(Long userId, InternReportDTO dto);

    /**
     * 我的周报
     */
    List<InternReport> getMyReports(Long userId);

    /**
     * 教师查看所有周报
     */
    List<InternReportVO> getTeacherReports();

    InternReport getReportDetail(Long userId, Long id);

    void updateReport(Long userId, Long id, InternReportDTO dto);

    void removeReport(Long userId, Long id);

    /**
     * 教师端：导出学生周报
     */
    void exportTeacherReportList(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException;

    /**
     * 学生端：导出我的周报
     */
    void exportMyReportList(Long userId, jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException;

    /**
     * 一键催缴周报
     */
    void remindReport();
}
