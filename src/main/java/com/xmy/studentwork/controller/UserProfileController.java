package com.xmy.studentwork.controller;

import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.common.util.JwtUtils;
import com.xmy.studentwork.entity.User;
import com.xmy.studentwork.entity.dto.ChangePasswordDTO;
import com.xmy.studentwork.entity.dto.UpdateProfileDTO;
import com.xmy.studentwork.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "个人中心")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserService userService;
    private final JwtUtils jwtUtils;

    @Operation(summary = "获取个人信息")
    @GetMapping("/profile/info")
    public Result<User> getInfo(HttpServletRequest request) {
        Long userId = jwtUtils.getUserId(request.getHeader("Authorization").substring(7));
        return Result.success(userService.getUserById(userId));
    }

    @Operation(summary = "修改个人资料")
    @PostMapping("/profile/update")
    public Result<String> updateProfile(@RequestBody @Valid UpdateProfileDTO dto, HttpServletRequest request) {
        Long userId = jwtUtils.getUserId(request.getHeader("Authorization").substring(7));
        userService.updateProfile(userId, dto);
        return Result.success();
    }

    @Operation(summary = "修改密码")
    @PostMapping("/password/change")
    public Result<String> changePassword(@RequestBody @Valid ChangePasswordDTO dto, HttpServletRequest request) {
        Long userId = jwtUtils.getUserId(request.getHeader("Authorization").substring(7));
        userService.changePassword(userId, dto);
        return Result.success();
    }
}
