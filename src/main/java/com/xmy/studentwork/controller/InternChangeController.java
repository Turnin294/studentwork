package com.xmy.studentwork.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.common.util.JwtUtils;
import com.xmy.studentwork.entity.InternChange;
import com.xmy.studentwork.entity.dto.InternChangeDTO;
import com.xmy.studentwork.service.InternChangeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "实习变更管理")
@RestController
@RequestMapping("/change")
@RequiredArgsConstructor
public class InternChangeController {

    private final InternChangeService internChangeService;
    private final JwtUtils jwtUtils;

    @Operation(summary = "学生提交变更申请")
    @PostMapping("/student/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<String> submit(@RequestBody @Valid InternChangeDTO dto, HttpServletRequest request) {
        Long userId = jwtUtils.getUserId(request.getHeader("Authorization").substring(7));
        internChangeService.submitChange(userId, dto);
        return Result.success();
    }

    @Operation(summary = "学生查看变更记录")
    @GetMapping("/student/list")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<Page<InternChange>> listMy(
            @RequestParam(defaultValue = "1", value = "page") Integer page,
            @RequestParam(defaultValue = "10", value = "size") Integer size,
            HttpServletRequest request) {
        Long userId = jwtUtils.getUserId(request.getHeader("Authorization").substring(7));
        return Result.success(internChangeService.getMyChanges(userId, page, size));
    }

    @Operation(summary = "教师查看待审核变更")
    @GetMapping("/teacher/pending")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Page<InternChange>> listPending(
            @RequestParam(defaultValue = "1", value = "page") Integer page,
            @RequestParam(defaultValue = "10", value = "size") Integer size) {
        return Result.success(internChangeService.getPendingChanges(page, size));
    }

    @Operation(summary = "教师审核变更")
    @PostMapping("/teacher/audit")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<String> audit(@RequestParam(value = "changeId") Long changeId,
            @RequestParam(value = "status") Integer status,
            @RequestParam(required = false, value = "reason") String reason) {
        internChangeService.auditChange(changeId, status, reason);
        return Result.success();
    }
}
