package com.xmy.studentwork.controller;

import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.common.util.JwtUtils;
import com.xmy.studentwork.entity.InternAgreement;
import com.xmy.studentwork.entity.dto.AgreementDTO;
import com.xmy.studentwork.service.InternAgreementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.xmy.studentwork.common.annotation.Log;
import com.xmy.studentwork.common.enums.BusinessType;
import com.xmy.studentwork.entity.dto.AuditDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "三方协议管理")
@RestController
@RequestMapping("/agreement")
@RequiredArgsConstructor
public class InternAgreementController {

    private final InternAgreementService agreementService;
    private final JwtUtils jwtUtils;

    @Operation(summary = "提交协议 (学生)")
    @PostMapping("/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<String> submit(@RequestBody AgreementDTO dto, HttpServletRequest request) {
        Long userId = jwtUtils.getUserId(request.getHeader("Authorization").substring(7));
        agreementService.submit(userId, dto.getFileUrl());
        return Result.success();
    }

    @Operation(summary = "确认协议 (企业)")
    @PostMapping("/confirm")
    @PreAuthorize("hasRole('COMPANY')")
    public Result<String> confirm(@RequestParam(value = "id") Long id, HttpServletRequest request) {
        Long userId = jwtUtils.getUserId(request.getHeader("Authorization").substring(7));
        agreementService.confirm(userId, id);
        return Result.success();
    }

    @Operation(summary = "教师审核")
    @PostMapping("/audit")
    @PreAuthorize("hasRole('TEACHER')")
    @Log(title = "审核三方协议", businessType = BusinessType.AUDIT)
    public Result<String> audit(@RequestBody @Valid AuditDTO dto) {
        agreementService.audit(dto);
        return Result.success();
    }

    @Operation(summary = "我的协议列表")
    @GetMapping("/list")
    public Result<List<InternAgreement>> list(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        Long userId = jwtUtils.getUserId(token);
        String role = jwtUtils.getRole(token);
        return Result.success(agreementService.list(userId, role));
    }
}
