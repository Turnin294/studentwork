package com.xmy.studentwork.controller;

import com.xmy.studentwork.common.annotation.Log;
import com.xmy.studentwork.common.enums.BusinessType;
import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.entity.dto.ScoreWeightDTO;
import com.xmy.studentwork.service.SysConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理端-系统配置")
@RestController
@RequestMapping("/admin/config")
@RequiredArgsConstructor
public class ConfigController {

    private final SysConfigService sysConfigService;

    @Operation(summary = "获取成绩权重配置")
    @GetMapping("/score-weight")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<ScoreWeightDTO> getScoreWeight() {
        return Result.success(sysConfigService.getScoreWeight());
    }

    @Operation(summary = "更新成绩权重配置")
    @PostMapping("/score-weight")
    @PreAuthorize("hasRole('ADMIN')")
    @Log(title = "更新成绩权重配置", businessType = BusinessType.UPDATE)
    public Result<String> updateScoreWeight(@RequestBody @Valid ScoreWeightDTO dto) {
        sysConfigService.updateScoreWeight(dto);
        return Result.success("权重配置更新成功");
    }
}
