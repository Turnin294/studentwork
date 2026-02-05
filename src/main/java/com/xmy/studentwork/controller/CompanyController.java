package com.xmy.studentwork.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.common.util.JwtUtils;
import com.xmy.studentwork.entity.InternApply;
import com.xmy.studentwork.entity.dto.EvaluateDTO;
import com.xmy.studentwork.service.InternApplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "企业端-实习评价")
@RestController
@RequestMapping("/company")
@RequiredArgsConstructor
public class CompanyController {

    private final InternApplyService internApplyService;
    private final JwtUtils jwtUtils;

    @Operation(summary = "企业给学生评分")
    @PostMapping("/evaluate")
    @PreAuthorize("hasRole('COMPANY')")
    public Result<String> evaluate(@RequestBody @Valid EvaluateDTO dto) {
        internApplyService.evaluateByCompany(dto);
        return Result.success();
    }
}
