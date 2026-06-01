package com.xmy.studentwork.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.entity.User;
import com.xmy.studentwork.entity.dto.UserDTO;
import com.xmy.studentwork.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.xmy.studentwork.common.annotation.Log;
import com.xmy.studentwork.common.enums.BusinessType;
import com.xmy.studentwork.entity.dto.AdminUserStatusDTO;

@Tag(name = "管理端-用户管理")
@RestController
@RequestMapping("/admin/user")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @Operation(summary = "用户列表")
    @GetMapping("/page")
    public Result<Page<User>> page(@RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "keyword", required = false) String keyword) {
        // 这里理应校验当前用户是否为Admin，但为了从简暂略
        return Result.success(userService.getUserPage(page, size, keyword));
    }

    @Operation(summary = "更新用户状态")
    @PostMapping("/user/status")
    @Log(title = "更新用户状态", businessType = BusinessType.UPDATE)
    public Result<String> updateUserStatus(@RequestBody @Valid AdminUserStatusDTO dto) {
        userService.updateUserStatus(dto);
        return Result.success();
    }

    @Operation(summary = "新增用户")
    @PostMapping("/add")
    @Log(title = "新增用户", businessType = BusinessType.INSERT)
    public Result<String> add(@RequestBody @Valid UserDTO dto) {
        userService.addUser(dto);
        return Result.success();
    }

    @Operation(summary = "修改用户")
    @PutMapping("/{id}")
    @Log(title = "修改用户", businessType = BusinessType.UPDATE)
    public Result<String> update(@PathVariable("id") Long id, @RequestBody @Valid UserDTO dto) {
        userService.updateUser(id, dto);
        return Result.success();
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    @Log(title = "删除用户", businessType = BusinessType.DELETE)
    public Result<String> remove(@PathVariable("id") Long id) {
        userService.removeUser(id);
        return Result.success();
    }

    @Operation(summary = "重置密码")
    @PostMapping("/reset-password/{id}")
    @Log(title = "重置密码", businessType = BusinessType.UPDATE)
    public Result<String> resetPwd(@PathVariable("id") Long id) {
        userService.resetPassword(id);
        return Result.success("密码已重置为 123456");
    }

    private final com.xmy.studentwork.service.SysOperLogService sysOperLogService;
    private final com.xmy.studentwork.service.AdminDashboardService adminDashboardService;

    @Operation(summary = "操作日志列表")
    @GetMapping("/log/page")
    public Result<Page<com.xmy.studentwork.entity.SysOperLog>> logPage(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "operName", required = false) String operName,
            @RequestParam(value = "status", required = false) Integer status) {
        return Result.success(sysOperLogService.getLogPage(page, size, operName, status));
    }

    @Operation(summary = "管理员仪表盘统计")
    @GetMapping("/dashboard/stats")
    public Result<com.xmy.studentwork.entity.vo.AdminDashboardVO> dashboardStats() {
        return Result.success(adminDashboardService.getStats());
    }

    @Operation(summary = "管理员仪表盘图表")
    @GetMapping("/dashboard/charts")
    public Result<com.xmy.studentwork.entity.vo.DashboardChartsVO> dashboardCharts() {
        return Result.success(adminDashboardService.getCharts());
    }

    @Operation(summary = "下载用户导入模板")
    @GetMapping({"/user/import/template", "/import/template"})
    public void downloadImportTemplate(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        userService.downloadImportTemplate(response);
    }

    @Operation(summary = "导出用户列表")
    @GetMapping("/export")
    public void exportUsers(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        userService.exportUsers(response);
    }

    @Operation(summary = "批量导入用户")
    @PostMapping({"/user/import", "/import"})
    @Log(title = "批量导入用户", businessType = BusinessType.IMPORT)
    public Result<com.xmy.studentwork.entity.dto.ImportResultDTO> importUsers(
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        if (file.isEmpty()) {
            return Result.fail("文件不能为空");
        }

        try {
            com.xmy.studentwork.entity.dto.ImportResultDTO result = userService.importUsers(file.getInputStream());
            return Result.success(result);
        } catch (Exception e) {
            return Result.fail("导入失败：" + e.getMessage());
        }
    }
}
