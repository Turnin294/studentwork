package com.xmy.studentwork.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.common.result.Result;
import com.xmy.studentwork.common.util.JwtUtils;
import com.xmy.studentwork.entity.InternAttendance;
import com.xmy.studentwork.entity.dto.AttendanceDTO;
import com.xmy.studentwork.service.AttendanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "实习考勤")
@RestController
@RequestMapping("/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final JwtUtils jwtUtils;

    @Operation(summary = "学生打卡")
    @PostMapping("/sign")
    public Result<String> sign(@RequestBody @Valid AttendanceDTO dto, HttpServletRequest request) {
        Long userId = jwtUtils.getUserId(request.getHeader("Authorization").substring(7));
        attendanceService.sign(userId, dto);
        return Result.success();
    }

    @Operation(summary = "我的考勤记录")
    @GetMapping("/my")
    public Result<Page<InternAttendance>> my(@RequestParam(defaultValue = "1", value = "page") Integer page,
            @RequestParam(defaultValue = "31", value = "size") Integer size,
            HttpServletRequest request) {
        Long userId = jwtUtils.getUserId(request.getHeader("Authorization").substring(7));
        return Result.success(attendanceService.getMyAttendance(userId, page, size));
    }

    @Operation(summary = "教师查看打卡统计")
    @GetMapping("/teacher/list")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('TEACHER')")
    public Result<Page<com.xmy.studentwork.entity.vo.AttendanceVO>> listTeacher(
            @RequestParam(defaultValue = "1", value = "page") Integer page,
            @RequestParam(defaultValue = "10", value = "size") Integer size,
            @RequestParam(required = false, value = "studentName") String studentName) {
        return Result.success(attendanceService.getTeacherAttendanceList(page, size, studentName));
    }

    @Operation(summary = "导出考勤记录")
    @GetMapping("/teacher/export")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('TEACHER')")
    public void exportTeacher(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        attendanceService.exportTeacherAttendanceList(response);
    }
}
