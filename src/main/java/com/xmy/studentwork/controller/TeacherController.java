package com.xmy.studentwork.controller;

import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.entity.dto.AuditDTO;
import com.xmy.studentwork.entity.vo.InternApplyVO;
import com.xmy.studentwork.service.InternApplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.xmy.studentwork.common.annotation.Log;
import com.xmy.studentwork.common.enums.BusinessType;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import com.xmy.studentwork.common.util.JwtUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "教师端-实习审批")
@RestController
@RequestMapping("/teacher/apply")
@RequiredArgsConstructor
public class TeacherController {

    private final InternApplyService internApplyService;
    private final JwtUtils jwtUtils;

    @Operation(summary = "申请列表")
    @GetMapping("/list")
    public Result<List<InternApplyVO>> list(HttpServletRequest request) {
        // 企业和学校教师共用此接口
        Long userId = jwtUtils.getUserId(request.getHeader("Authorization").substring(7));
        return Result.success(internApplyService.getTeacherApplyList(userId));
    }

    @Operation(summary = "仪表盘统计")
    @GetMapping("/dashboard/stats")
    public Result<com.xmy.studentwork.entity.vo.TeacherDashboardVO> dashboardStats() {
        return Result.success(internApplyService.getTeacherDashboardStats());
    }

    @Operation(summary = "仪表盘图表")
    @GetMapping("/dashboard/charts")
    public Result<com.xmy.studentwork.entity.vo.DashboardChartsVO> dashboardCharts() {
        return Result.success(internApplyService.getTeacherDashboardCharts());
    }

    @Operation(summary = "导出申请(Excel)")
    @GetMapping("/export")
    public void export(HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response)
            throws java.io.IOException {
        Long userId = jwtUtils.getUserId(request.getHeader("Authorization").substring(7));
        internApplyService.exportTeacherApplyList(userId, response);
    }

    @Operation(summary = "审核申请")
    @PostMapping("/audit")
    public Result<String> audit(@RequestBody @Valid AuditDTO dto) {
        internApplyService.auditApply(dto.getId(), dto.getStatus());
        return Result.success();
    }

    @Operation(summary = "审批实习申请")
    @PostMapping("/audit/apply")
    @PreAuthorize("hasRole('TEACHER')")
    @Log(title = "审批实习申请", businessType = BusinessType.AUDIT)
    public Result<String> auditApply(@RequestBody @Valid AuditDTO dto, HttpServletRequest request) {
        Long userId = jwtUtils.getUserId(request.getHeader("Authorization").substring(7));
        internApplyService.auditApply(userId, dto);
        return Result.success();
    }

    @Operation(summary = "实习评分")
    @PostMapping("/evaluate")
    public Result<String> evaluate(@RequestBody @Valid com.xmy.studentwork.entity.dto.EvaluateDTO dto) {
        internApplyService.evaluateApply(dto);
        return Result.success();
    }
}
