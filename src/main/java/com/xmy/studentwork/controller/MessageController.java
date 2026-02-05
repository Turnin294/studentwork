package com.xmy.studentwork.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.common.util.JwtUtils;
import com.xmy.studentwork.entity.SysMessage;
import com.xmy.studentwork.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "个人消息")
@RestController
@RequestMapping("/student/message")
@RequiredArgsConstructor
public class MessageController {
    private final MessageService messageService;
    private final JwtUtils jwtUtils;

    @Operation(summary = "我的消息列表")
    @GetMapping("/list")
    public Result<Page<SysMessage>> list(@RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            HttpServletRequest request) {
        Long userId = getUserId(request);
        return Result.success(messageService.getMyMessages(userId, page, size));
    }

    @Operation(summary = "标记已读")
    @PostMapping("/read/{id}")
    public Result<String> read(@PathVariable("id") Long id, HttpServletRequest request) {
        Long userId = getUserId(request);
        messageService.read(userId, id);
        return Result.success();
    }

    @Operation(summary = "未读数量")
    @GetMapping("/unread-count")
    public Result<Long> unreadCount(HttpServletRequest request) {
        return Result.success(messageService.getUnreadCount(getUserId(request)));
    }

    private Long getUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtils.getUserId(token);
    }
}
