package com.xmy.studentwork.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.entity.InternApply;
import com.xmy.studentwork.entity.InternAttendance;
import com.xmy.studentwork.entity.dto.AttendanceDTO;
import com.xmy.studentwork.mapper.InternApplyMapper;
import com.xmy.studentwork.mapper.InternAttendanceMapper;
import com.xmy.studentwork.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final InternAttendanceMapper attendanceMapper;
    private final InternApplyMapper internApplyMapper;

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

        // 3. 记录打卡
        InternAttendance attendance = new InternAttendance();
        attendance.setStudentId(userId);
        attendance.setInternApplyId(activeApply.getId());
        attendance.setAttendanceDate(LocalDate.now());
        attendance.setAttendanceTime(LocalTime.now());
        attendance.setAddress(dto.getAddress());
        attendance.setLongitude(dto.getLongitude());
        attendance.setLatitude(dto.getLatitude());
        attendance.setStatus(1); // 默认正常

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
                        .orderByDesc(InternAttendance::getAttendanceDate));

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
                    // Set Company Name
                    com.xmy.studentwork.entity.InternApply apply = finalApplyMap.get(record.getInternApplyId());
                    if (apply != null) {
                        vo.setCompanyName(apply.getCompanyName());
                    }
                    return vo;
                }).toList();

        Page<com.xmy.studentwork.entity.vo.AttendanceVO> resultPage = new Page<>();
        cn.hutool.core.bean.BeanUtil.copyProperties(attendancePage, resultPage);
        resultPage.setRecords(voList);

        return resultPage;
    }
}
