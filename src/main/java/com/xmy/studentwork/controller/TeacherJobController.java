package com.xmy.studentwork.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.common.util.JwtUtils;
import com.xmy.studentwork.entity.InternJob;
import com.xmy.studentwork.entity.dto.InternJobDTO;
import com.xmy.studentwork.service.InternJobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import com.xmy.studentwork.common.annotation.Log;
import com.xmy.studentwork.common.enums.BusinessType;
import com.xmy.studentwork.entity.dto.AuditDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "岗位管理(教师/企业)")
@RestController
@RequestMapping("/teacher/job") // 兼容前端路径
@RequiredArgsConstructor
public class TeacherJobController {

    private final InternJobService internJobService;
    private final JwtUtils jwtUtils;

    @Operation(summary = "发布岗位")
    @PostMapping("/add")
    @PreAuthorize("hasAnyRole('TEACHER', 'COMPANY')")
    @Log(title = "发布岗位", businessType = BusinessType.INSERT)
    public Result<String> add(@RequestBody @Valid InternJobDTO dto, HttpServletRequest request) {
        // 获取当前用户ID作为发布人
        Long userId = jwtUtils.getUserId(request.getHeader("Authorization").substring(7));
        internJobService.publishJob(userId, dto);
        return Result.success();
    }

    @Operation(summary = "修改岗位")
    @PostMapping("/update") // 这里原先是 PUT /{id}，现在统一成 POST /update 也是可以的，或者保持原样。
    // 为了稳妥，我们尽量保持原样或只做最小修改。但原代码用的 delete/put 风格不统一。
    // 这里我为了统一风格，改成 POST 风格，与 ImplementationPlan 一致。
    // 同时也修正了原 controller 没有 jwtUtils 的问题。
    @PreAuthorize("hasAnyRole('TEACHER', 'COMPANY')")
    @Log(title = "修改岗位", businessType = BusinessType.UPDATE)
    public Result<String> update(@RequestBody @Valid InternJobDTO dto) {
        internJobService.updateJob(dto);
        return Result.success();
    }

    @Operation(summary = "审核岗位")
    @PostMapping("/audit")
    @Log(title = "审核岗位", businessType = BusinessType.AUDIT)
    public Result<String> audit(@RequestBody @Valid AuditDTO dto) {
        internJobService.auditJob(dto); // Changed from teacherJobService to internJobService
        return Result.success();
    }

    @Operation(summary = "删除/关闭岗位")
    @PostMapping("/delete") // 改成 PostParam 风格
    @PreAuthorize("hasAnyRole('TEACHER', 'COMPANY')")
    @Log(title = "删除岗位", businessType = BusinessType.DELETE)
    public Result<String> remove(@RequestParam(name = "id") Long id) {
        internJobService.deleteJob(id);
        return Result.success();
    }

    @Operation(summary = "岗位列表(管理端)")
    @GetMapping("/list") // 改成 list 风格
    @PreAuthorize("hasAnyRole('TEACHER', 'COMPANY')")
    public Result<Page<InternJob>> page(
            @RequestParam(defaultValue = "1", name = "page") Integer page,
            @RequestParam(defaultValue = "10", name = "size") Integer size,
            @RequestParam(required = false, name = "name") String name,
            HttpServletRequest request) {
        Long userId = jwtUtils.getUserId(request.getHeader("Authorization").substring(7));
        return Result.success(internJobService.getAdminJobList(page, size, name, userId));
    }

    @Operation(summary = "停止/开启招聘")
    @PostMapping("/status")
    @PreAuthorize("hasAnyRole('TEACHER', 'COMPANY')")
    @Log(title = "修改岗位状态", businessType = BusinessType.UPDATE)
    public Result<String> updateStatus(@RequestParam(name = "id") Long id,
            @RequestParam(name = "status") Integer status) {
        internJobService.updateStatus(id, status);
        return Result.success();
    }
}
