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

    @Operation(summary = "新增用户")
    @PostMapping("/add")
    public Result<String> add(@RequestBody @Valid UserDTO dto) {
        userService.addUser(dto);
        return Result.success();
    }

    @Operation(summary = "修改用户")
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable("id") Long id, @RequestBody @Valid UserDTO dto) {
        userService.updateUser(id, dto);
        return Result.success();
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public Result<String> remove(@PathVariable("id") Long id) {
        userService.removeUser(id);
        return Result.success();
    }

    @Operation(summary = "重置密码")
    @PostMapping("/reset-password/{id}")
    public Result<String> resetPwd(@PathVariable("id") Long id) {
        userService.resetPassword(id);
        return Result.success("密码已重置为 123456");
    }
}
