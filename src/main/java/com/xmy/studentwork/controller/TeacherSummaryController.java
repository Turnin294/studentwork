package com.xmy.studentwork.controller;

import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.entity.InternSummary;
import com.xmy.studentwork.service.InternSummaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "教师端-实习总结查阅")
@RestController
@RequestMapping("/teacher/summary")
@RequiredArgsConstructor
public class TeacherSummaryController {

    private final InternSummaryService internSummaryService;

    @Operation(summary = "查询实习总结详情(根据申请ID)")
    @GetMapping("/detail/{applyId}")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<InternSummary> detailByApplyId(@PathVariable("applyId") Long applyId) {
        InternSummary summary = internSummaryService.getSummaryByApplyId(applyId);
        return Result.success(summary);
    }
}
