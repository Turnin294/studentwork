package com.xmy.studentwork.controller;

import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.entity.vo.InternReportVO;
import com.xmy.studentwork.service.InternReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "教师端-周报查阅")
@RestController
@RequestMapping("/teacher/report")
@RequiredArgsConstructor
public class TeacherReportController {

    private final InternReportService internReportService;

    @Operation(summary = "所有学生周报")
    @GetMapping("/list")
    public Result<List<InternReportVO>> list() {
        return Result.success(internReportService.getTeacherReports());
    }

    @Operation(summary = "导出周报记录")
    @GetMapping("/export")
    public void export(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        internReportService.exportTeacherReportList(response);
    }

    @Operation(summary = "一键催更周报")
    @PostMapping("/remind")
    public Result<String> remindReport() {
        internReportService.remindReport();
        return Result.success();
    }
}
