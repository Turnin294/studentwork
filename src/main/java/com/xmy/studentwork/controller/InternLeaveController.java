package com.xmy.studentwork.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.common.util.JwtUtils;
import com.xmy.studentwork.entity.InternLeave;
import com.xmy.studentwork.entity.dto.InternLeaveDTO;
import com.xmy.studentwork.service.InternLeaveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "实习请假管理")
@RestController
@RequestMapping("/leave")
@RequiredArgsConstructor
public class InternLeaveController {

    private final InternLeaveService internLeaveService;
    private final JwtUtils jwtUtils;

    @Operation(summary = "学生提交请假申请")
    @PostMapping("/student/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<String> submit(@RequestBody @Valid InternLeaveDTO dto, HttpServletRequest request) {
        Long userId = jwtUtils.getUserId(request.getHeader("Authorization").substring(7));
        internLeaveService.submitLeave(userId, dto);
        return Result.success();
    }

    @Operation(summary = "学生查看请假记录")
    @GetMapping("/student/list")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<Page<InternLeave>> listMy(
            @RequestParam(defaultValue = "1", name = "page") Integer page,
            @RequestParam(defaultValue = "10", name = "size") Integer size,
            HttpServletRequest request) {
        Long userId = jwtUtils.getUserId(request.getHeader("Authorization").substring(7));
        return Result.success(internLeaveService.getMyLeaves(userId, page, size));
    }

    @Operation(summary = "教师查看待审核请假")
    @GetMapping("/teacher/pending")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<Page<com.xmy.studentwork.entity.vo.InternLeaveVO>> listPending(
            @RequestParam(defaultValue = "1", name = "page") Integer page,
            @RequestParam(defaultValue = "10", name = "size") Integer size) {
        return Result.success(internLeaveService.getPendingLeaves(page, size));
    }

    @Operation(summary = "教师审核请假")
    @PostMapping("/teacher/audit")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<String> audit(@RequestParam(name = "leaveId") Long leaveId,
            @RequestParam(name = "status") Integer status,
            @RequestParam(required = false, name = "reason") String reason) {
        internLeaveService.auditLeave(leaveId, status, reason);
        return Result.success();
    }
}
