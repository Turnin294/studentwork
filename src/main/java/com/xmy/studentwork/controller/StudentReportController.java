package com.xmy.studentwork.controller;

import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.common.util.JwtUtils;
import com.xmy.studentwork.entity.InternReport;
import com.xmy.studentwork.entity.dto.InternReportDTO;
import com.xmy.studentwork.service.InternReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "学生端-周报管理")
@RestController
@RequestMapping("/student/report")
@RequiredArgsConstructor
public class StudentReportController {

    private final InternReportService internReportService;
    private final JwtUtils jwtUtils;

    @Operation(summary = "提交周报")
    @PostMapping("/submit")
    public Result<String> submit(@RequestBody @Valid InternReportDTO dto, HttpServletRequest request) {
        Long userId = getUserId(request);
        internReportService.submitReport(userId, dto);
        return Result.success();
    }

    @Operation(summary = "查询我的周报")
    @GetMapping("/list")
    public Result<List<InternReport>> list(HttpServletRequest request) {
        Long userId = getUserId(request);
        return Result.success(internReportService.getMyReports(userId));
    }

    @Operation(summary = "周报详情")
    @GetMapping("/{id}")
    public Result<InternReport> detail(@PathVariable("id") Long id, HttpServletRequest request) {
        Long userId = getUserId(request);
        return Result.success(internReportService.getReportDetail(userId, id));
    }

    @Operation(summary = "修改周报")
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable("id") Long id, @RequestBody @Valid InternReportDTO dto,
            HttpServletRequest request) {
        Long userId = getUserId(request);
        internReportService.updateReport(userId, id, dto);
        return Result.success();
    }

    @Operation(summary = "删除周报")
    @DeleteMapping("/{id}")
    public Result<String> remove(@PathVariable("id") Long id, HttpServletRequest request) {
        Long userId = getUserId(request);
        internReportService.removeReport(userId, id);
        return Result.success();
    }

    @Operation(summary = "导出我的周报")
    @GetMapping("/export")
    public void export(HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response)
            throws java.io.IOException {
        Long userId = getUserId(request);
        internReportService.exportMyReportList(userId, response);
    }

    private Long getUserId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return jwtUtils.getUserId(authHeader.substring(7));
        }
        return jwtUtils.getUserId(authHeader);
    }
}
