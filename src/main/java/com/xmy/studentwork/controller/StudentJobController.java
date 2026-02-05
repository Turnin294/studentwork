package com.xmy.studentwork.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.common.util.JwtUtils;
import com.xmy.studentwork.entity.InternJob;
import com.xmy.studentwork.entity.dto.JobApplyDTO;
import com.xmy.studentwork.service.InternApplyService;
import com.xmy.studentwork.service.InternJobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "学生端-校内选岗")
@RestController
@RequestMapping("/student/job")
@RequiredArgsConstructor
public class StudentJobController {

    private final InternJobService internJobService;
    private final InternApplyService internApplyService;
    private final JwtUtils jwtUtils;

    @Operation(summary = "查看招聘岗位")
    @GetMapping("/list")
    public Result<Page<InternJob>> list(@RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "keyword", required = false) String keyword) {
        // 学生只能看状态为 1 (招聘中) 的岗位
        return Result.success(internJobService.getJobPage(page, size, keyword, 1));
    }

    @Operation(summary = "岗位详情")
    @GetMapping("/{id}")
    public Result<InternJob> detail(@PathVariable("id") Long id) {
        return Result.success(internJobService.getJobDetail(id));
    }

    @Operation(summary = "申请岗位")
    @PostMapping("/apply")
    public Result<String> apply(@RequestBody @Valid JobApplyDTO dto, HttpServletRequest request) {
        Long userId = getUserId(request);
        internApplyService.submitJobApply(userId, dto);
        return Result.success();
    }

    private Long getUserId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return jwtUtils.getUserId(authHeader.substring(7));
        }
        return jwtUtils.getUserId(authHeader);
    }
}
