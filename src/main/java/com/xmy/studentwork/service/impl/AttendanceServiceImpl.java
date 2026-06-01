package com.xmy.studentwork.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.common.util.GeoUtils;
import com.xmy.studentwork.entity.InternApply;
import com.xmy.studentwork.entity.InternAttendance;
import com.xmy.studentwork.entity.InternJob;
import com.xmy.studentwork.entity.dto.AttendanceDTO;
import com.xmy.studentwork.mapper.InternApplyMapper;
import com.xmy.studentwork.mapper.InternAttendanceMapper;
import com.xmy.studentwork.mapper.InternJobMapper;
import com.xmy.studentwork.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final InternAttendanceMapper attendanceMapper;
    private final InternApplyMapper internApplyMapper;
    private final InternJobMapper internJobMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sign(Long userId, AttendanceDTO dto) {
        // 1. 校验是否在实习中
        InternApply activeApply = internApplyMapper.selectOne(new LambdaQueryWrapper<InternApply>()
                .eq(InternApply::getStudentId, userId)
                .eq(InternApply::getStatus, 3)); // 3:实习中
        if (activeApply == null) {
            throw new IllegalArgumentException("您当前没有正在进行的实习，无法打卡");
        }

        // 2. 校验今日是否已打卡
        Long count = attendanceMapper.selectCount(new LambdaQueryWrapper<InternAttendance>()
                .eq(InternAttendance::getStudentId, userId)
                .eq(InternAttendance::getAttendanceDate, LocalDate.now()));
        if (count > 0) {
            throw new IllegalArgumentException("今日已打卡，请勿重复操作");
        }

        // 3. 地理位置验证（如果提供了经纬度）
        int attendanceStatus = 1; // 默认正常
        if (dto.getLongitude() != null && dto.getLatitude() != null) {
            // 获取岗位信息，进而获取企业经纬度
            InternJob job = internJobMapper.selectById(activeApply.getJobId());
            if (job != null) {
                // 查询企业用户信息获取企业经纬度
                com.xmy.studentwork.entity.User companyUser = userMapper.selectOne(
                    new LambdaQueryWrapper<com.xmy.studentwork.entity.User>()
                        .eq(com.xmy.studentwork.entity.User::getRealName, job.getCompanyName())
                        .last("LIMIT 1")
                );

                if (companyUser != null && companyUser.getCompanyLongitude() != null
                    && companyUser.getCompanyLatitude() != null) {
                    // 计算距离，允许误差范围 500 米
                    double distance = GeoUtils.getDistance(
                        dto.getLatitude(), dto.getLongitude(),
                        companyUser.getCompanyLatitude(), companyUser.getCompanyLongitude()
                    );

                    if (distance > 500) {
                        // 距离超过500米，标记为异常打卡
                        attendanceStatus = 4; // 4: 异常（位置偏移）
                    }
                }
            }
        }

        // 4. 记录打卡
        InternAttendance attendance = new InternAttendance();
        attendance.setStudentId(userId);
        attendance.setInternApplyId(activeApply.getId());
        attendance.setAttendanceDate(LocalDate.now());
        attendance.setAttendanceTime(LocalTime.now());
        attendance.setAddress(dto.getAddress());
        attendance.setLongitude(dto.getLongitude());
        attendance.setLatitude(dto.getLatitude());
        attendance.setStatus(attendanceStatus);

        attendanceMapper.insert(attendance);
    }

    @Override
    public Page<InternAttendance> getMyAttendance(Long userId, Integer page, Integer size) {
        return attendanceMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<InternAttendance>()
                .eq(InternAttendance::getStudentId, userId)
                .orderByDesc(InternAttendance::getAttendanceDate));
    }

    @Override
    public Page<InternAttendance> getStudentAttendance(Long studentId, Integer page, Integer size) {
        return attendanceMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<InternAttendance>()
                .eq(InternAttendance::getStudentId, studentId)
                .orderByDesc(InternAttendance::getAttendanceDate));
    }

    private final com.xmy.studentwork.mapper.UserMapper userMapper;

    @Override
    public Page<com.xmy.studentwork.entity.vo.AttendanceVO> getTeacherAttendanceList(Integer page, Integer size,
            String studentName) {
        // 1. 先查符合名字的学生ID (如果提供了studentName)
        java.util.List<Long> studentIds = null;
        if (studentName != null && !studentName.isBlank()) {
            studentIds = userMapper.selectList(new LambdaQueryWrapper<com.xmy.studentwork.entity.User>()
                    .like(com.xmy.studentwork.entity.User::getRealName, studentName))
                    .stream().map(com.xmy.studentwork.entity.User::getId).toList();
            if (studentIds.isEmpty()) {
                return new Page<>(page, size);
            }
        }

        // 2. 分页查考勤
        Page<InternAttendance> attendancePage = attendanceMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<InternAttendance>()
                        .in(studentIds != null, InternAttendance::getStudentId, studentIds)
                        .orderByDesc(InternAttendance::getCreateTime));

        // 3. 转换 VO
        if (attendancePage.getRecords().isEmpty()) {
            return new Page<>(page, size);
        }

        java.util.List<Long> allStudentIds = attendancePage.getRecords().stream()
                .map(InternAttendance::getStudentId).distinct().toList();
        java.util.Map<Long, com.xmy.studentwork.entity.User> userMap = userMapper.selectBatchIds(allStudentIds).stream()
                .collect(java.util.stream.Collectors.toMap(com.xmy.studentwork.entity.User::getId, u -> u));

        // 3.1 查公司名称
        java.util.List<Long> allApplyIds = attendancePage.getRecords().stream()
                .map(InternAttendance::getInternApplyId).distinct().toList();
        java.util.Map<Long, com.xmy.studentwork.entity.InternApply> applyMap = new java.util.HashMap<>();
        if (!allApplyIds.isEmpty()) {
            applyMap = internApplyMapper.selectBatchIds(allApplyIds).stream()
                    .collect(java.util.stream.Collectors.toMap(com.xmy.studentwork.entity.InternApply::getId, a -> a));
        }
        final java.util.Map<Long, com.xmy.studentwork.entity.InternApply> finalApplyMap = applyMap;

        java.util.List<com.xmy.studentwork.entity.vo.AttendanceVO> voList = attendancePage.getRecords().stream()
                .map(record -> {
                    com.xmy.studentwork.entity.vo.AttendanceVO vo = cn.hutool.core.bean.BeanUtil.copyProperties(record,
                            com.xmy.studentwork.entity.vo.AttendanceVO.class);
                    // Set student Name
                    com.xmy.studentwork.entity.User user = userMap.get(record.getStudentId());
                    if (user != null) {
                        vo.setStudentName(user.getRealName());
                    }
                    if (studentName != null && !studentName.isBlank()) {
                        if (vo.getStudentName() == null || !vo.getStudentName().contains(studentName)) {
                            return null;
                        }
                    }
                    // Set Company Name
                    com.xmy.studentwork.entity.InternApply apply = finalApplyMap.get(record.getInternApplyId());
                    if (apply != null) {
                        vo.setCompanyName(apply.getCompanyName());
                    }
                    return vo;
                })
                .filter(java.util.Objects::nonNull)
                .toList();

        // Note: Filtering after paging is incorrect but kept simple as per original
        // logic.
        // Correct way is to query student IDs by name first.

        Page<com.xmy.studentwork.entity.vo.AttendanceVO> resultPage = new Page<>();
        cn.hutool.core.bean.BeanUtil.copyProperties(attendancePage, resultPage);
        resultPage.setRecords(voList);
        return resultPage;
    }

    @Override
    public void exportTeacherAttendanceList(jakarta.servlet.http.HttpServletResponse response)
            throws java.io.IOException {
        // 1. 获取所有数据 (不分页)
        java.util.List<InternAttendance> list = attendanceMapper.selectList(
                new LambdaQueryWrapper<InternAttendance>().orderByDesc(InternAttendance::getCreateTime));

        // 2. 准备关联数据
        java.util.List<Long> studentIds = list.stream().map(InternAttendance::getStudentId).distinct().toList();
        java.util.Map<Long, com.xmy.studentwork.entity.User> userMap = studentIds.isEmpty()
                ? new java.util.HashMap<>()
                : userMapper.selectBatchIds(studentIds).stream()
                        .collect(java.util.stream.Collectors.toMap(com.xmy.studentwork.entity.User::getId, u -> u));

        java.util.List<Long> applyIds = list.stream().map(InternAttendance::getInternApplyId).distinct().toList();
        java.util.Map<Long, com.xmy.studentwork.entity.InternApply> applyMap = new java.util.HashMap<>();
        if (!applyIds.isEmpty()) {
            applyMap = internApplyMapper.selectBatchIds(applyIds).stream()
                    .collect(java.util.stream.Collectors.toMap(com.xmy.studentwork.entity.InternApply::getId, a -> a));
        }
        final java.util.Map<Long, com.xmy.studentwork.entity.InternApply> finalApplyMap = applyMap;

        // 3. 转换 ExportVO
        java.util.List<com.xmy.studentwork.entity.excel.AttendanceExportVO> exportList = list.stream().map(record -> {
            com.xmy.studentwork.entity.excel.AttendanceExportVO vo = new com.xmy.studentwork.entity.excel.AttendanceExportVO();
            cn.hutool.core.bean.BeanUtil.copyProperties(record, vo);

            com.xmy.studentwork.entity.User user = userMap.get(record.getStudentId());
            if (user != null) {
                vo.setStudentName(user.getRealName());
            }

            com.xmy.studentwork.entity.InternApply apply = finalApplyMap.get(record.getInternApplyId());
            if (apply != null) {
                vo.setCompanyName(apply.getCompanyName());
            }

            vo.setStatusStr(getStatusText(record.getStatus()));

            return vo;
        }).toList();

        // 4. 写出
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = java.net.URLEncoder.encode("考勤记录_" + System.currentTimeMillis(), "UTF-8").replaceAll("\\+",
                "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        com.alibaba.excel.EasyExcel
                .write(response.getOutputStream(), com.xmy.studentwork.entity.excel.AttendanceExportVO.class)
                .sheet("考勤列表")
                .doWrite(exportList);
    }

    private String getStatusText(Integer status) {
        if (status == null)
            return "未知";
        return switch (status) {
            case 1 -> "正常";
            case 2 -> "迟到";
            case 3 -> "早退";
            case 4 -> "缺卡";
            default -> "未知";
        };
    }
}
