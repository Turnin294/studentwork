package com.xmy.studentwork.controller;

import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.entity.dto.AuditDTO;
import com.xmy.studentwork.entity.vo.InternApplyVO;
import com.xmy.studentwork.service.InternApplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "教师端-实习审批")
@RestController
@RequestMapping("/teacher/apply")
@RequiredArgsConstructor
public class TeacherController {

    private final InternApplyService internApplyService;

    @Operation(summary = "申请列表")
    @GetMapping("/list")
    public Result<List<InternApplyVO>> list() {
        // 实际场景应校验角色是否为 Teacher
        return Result.success(internApplyService.getTeacherApplyList());
    }

    @Operation(summary = "仪表盘统计")
    @GetMapping("/dashboard/stats")
    public Result<com.xmy.studentwork.entity.vo.TeacherDashboardVO> dashboardStats() {
        return Result.success(internApplyService.getTeacherDashboardStats());
    }

    @Operation(summary = "导出申请(Excel)")
    @GetMapping("/export")
    public void export(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        internApplyService.exportTeacherApplyList(response);
    }

    @Operation(summary = "审核申请")
    @PostMapping("/audit")
    public Result<String> audit(@RequestBody @Valid AuditDTO dto) {
        internApplyService.auditApply(dto.getId(), dto.getStatus());
        return Result.success();
    }

    @Operation(summary = "实习评分")
    @PostMapping("/evaluate")
    public Result<String> evaluate(@RequestBody @Valid com.xmy.studentwork.entity.dto.EvaluateDTO dto) {
        internApplyService.evaluateApply(dto);
        return Result.success();
    }
}
