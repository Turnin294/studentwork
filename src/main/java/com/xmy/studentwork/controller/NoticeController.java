package com.xmy.studentwork.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.common.util.JwtUtils;
import com.xmy.studentwork.entity.SysNotice;
import com.xmy.studentwork.entity.dto.NoticeDTO;
import com.xmy.studentwork.service.NoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "系统公告")
@RestController
@RequestMapping("/common/notice")
@RequiredArgsConstructor
public class NoticeController {
    private final NoticeService noticeService;
    private final JwtUtils jwtUtils;

    @Operation(summary = "发布公告 (教师)")
    @PostMapping("/add")
    public Result<String> add(@RequestBody @Valid NoticeDTO dto, HttpServletRequest request) {
        Long userId = jwtUtils.getUserId(request.getHeader("Authorization").substring(7));
        noticeService.addNotice(userId, dto);
        return Result.success();
    }

    @Operation(summary = "删除公告 (教师)")
    @DeleteMapping("/{id}")
    public Result<String> remove(@PathVariable("id") Long id) {
        noticeService.removeNotice(id);
        return Result.success();
    }

    @Operation(summary = "公告列表 (全员)")
    @GetMapping("/page")
    public Result<Page<SysNotice>> page(@RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "keyword", required = false) String keyword) {
        return Result.success(noticeService.getNoticePage(page, size, keyword));
    }
}
