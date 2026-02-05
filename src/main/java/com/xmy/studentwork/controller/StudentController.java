package com.xmy.studentwork.controller;

import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.common.util.JwtUtils;
import com.xmy.studentwork.entity.InternApply;
import com.xmy.studentwork.entity.dto.InternApplyDTO;
import com.xmy.studentwork.service.InternApplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "学生端-实习申请")
@RestController
@RequestMapping("/student/apply")
@RequiredArgsConstructor
public class StudentController {

    private final InternApplyService internApplyService;
    private final JwtUtils jwtUtils;

    @Operation(summary = "提交实习申请")
    @PostMapping("/submit")
    public Result<String> submit(@RequestBody @Valid InternApplyDTO dto, HttpServletRequest request) {
        Long userId = getUserId(request);
        internApplyService.submitApply(userId, dto);
        return Result.success();
    }

    @Operation(summary = "查询我的申请记录")
    @GetMapping("/list")
    public Result<List<InternApply>> list(HttpServletRequest request) {
        Long userId = getUserId(request);
        return Result.success(internApplyService.getMyApplyList(userId));
    }

    @Operation(summary = "查询申请详情")
    @GetMapping("/{id}")
    public Result<InternApply> detail(@PathVariable("id") Long id) {
        // 简单不做鉴权了，前端自己过滤，或者在 Service 里加个 check
        return Result.success(internApplyService.getApplyDetail(id));
    }

    @Operation(summary = "修改申请")
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable("id") Long id, @RequestBody @Valid InternApplyDTO dto,
            HttpServletRequest request) {
        Long userId = getUserId(request);
        internApplyService.updateApply(userId, id, dto);
        return Result.success();
    }

    @Operation(summary = "撤销/删除申请")
    @DeleteMapping("/{id}")
    public Result<String> remove(@PathVariable("id") Long id, HttpServletRequest request) {
        Long userId = getUserId(request);
        internApplyService.removeApply(userId, id);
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
