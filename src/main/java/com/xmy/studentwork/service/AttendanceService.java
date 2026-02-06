package com.xmy.studentwork.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.entity.InternAttendance;
import com.xmy.studentwork.entity.dto.AttendanceDTO;

public interface AttendanceService {
    /**
     * 学生打卡
     */
    void sign(Long userId, AttendanceDTO dto);

    /**
     * 我的考勤记录
     */
    Page<InternAttendance> getMyAttendance(Long userId, Integer page, Integer size);

    /**
     * 教师查看学生考勤
     */
    Page<InternAttendance> getStudentAttendance(Long studentId, Integer page, Integer size);

    /**
     * 教师查看所有考勤 (带学生姓名)
     */
    Page<com.xmy.studentwork.entity.vo.AttendanceVO> getTeacherAttendanceList(Integer page, Integer size,
            String studentName);

    /**
     * 教师端：导出学生考勤
     */
    void exportTeacherAttendanceList(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException;
}
