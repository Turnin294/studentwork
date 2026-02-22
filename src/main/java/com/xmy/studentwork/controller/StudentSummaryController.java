package com.xmy.studentwork.controller;

import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.common.util.JwtUtils;
import com.xmy.studentwork.entity.InternSummary;
import com.xmy.studentwork.entity.dto.InternSummaryDTO;
import com.xmy.studentwork.service.InternSummaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "学生端-实习总结")
@RestController
@RequestMapping("/student/summary")
@RequiredArgsConstructor
public class StudentSummaryController {

    private final InternSummaryService internSummaryService;
    private final JwtUtils jwtUtils;

    @Operation(summary = "提交实习总结")
    @PostMapping("/submit")
    public Result<String> submit(@RequestBody @Valid InternSummaryDTO dto, HttpServletRequest request) {
        Long userId = jwtUtils.getUserId(request.getHeader("Authorization").substring(7));
        internSummaryService.submitSummary(userId, dto);
        return Result.success();
    }

    @Operation(summary = "查询实习总结详情(根据申请ID)")
    @GetMapping("/detail/{applyId}")
    public Result<InternSummary> detailByApplyId(@PathVariable("applyId") Long applyId, HttpServletRequest request) {
        Long userId = jwtUtils.getUserId(request.getHeader("Authorization").substring(7));
        InternSummary summary = internSummaryService.getSummaryByApplyId(applyId);
        // 简单越权校验（不严谨，或者在service做更深度的校验）
        if (summary != null && !summary.getStudentId().equals(userId)) {
            return Result.fail(403, "无权查看他人的实习总结");
        }
        return Result.success(summary);
    }
}
