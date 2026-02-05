package com.xmy.studentwork.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xmy.studentwork.entity.InternApply;
import com.xmy.studentwork.entity.InternAttendance;
import com.xmy.studentwork.entity.InternLeave;
import com.xmy.studentwork.mapper.InternApplyMapper;
import com.xmy.studentwork.mapper.InternAttendanceMapper;
import com.xmy.studentwork.mapper.InternLeaveMapper;
import com.xmy.studentwork.mapper.UserMapper;
import com.xmy.studentwork.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class RiskAlertTask {

    private final InternApplyMapper internApplyMapper;
    private final InternAttendanceMapper internAttendanceMapper;
    private final InternLeaveMapper internLeaveMapper;
    private final MessageService messageService;
    private final UserMapper userMapper;

    /**
     * 每天凌晨 2:00 执行
     * 检查连续 3 天未打卡且未请假的学生
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void chatRisk() {
        log.info("开始执行实习风险排查...");

        // 1. 获取所有实习中的申请
        List<InternApply> interningList = internApplyMapper.selectList(new LambdaQueryWrapper<InternApply>()
                .eq(InternApply::getStatus, 3)); // 3:实习中

        if (interningList.isEmpty()) {
            return;
        }

        // 预加载: 获取所有教师ID (用于群发报警)
        List<Long> teacherIds = userMapper.selectUserIdsByRoleCode("ROLE_TEACHER");

        LocalDate today = LocalDate.now();
        LocalDate threeDaysAgo = today.minusDays(3);

        for (InternApply apply : interningList) {
            Long studentId = apply.getStudentId();

            // 2. 检查最近3天是否有打卡记录
            // 只要有一天打了，就算安全
            Long attendanceCount = internAttendanceMapper.selectCount(new LambdaQueryWrapper<InternAttendance>()
                    .eq(InternAttendance::getStudentId, studentId)
                    .ge(InternAttendance::getAttendanceDate, threeDaysAgo)
                    .le(InternAttendance::getAttendanceDate, today));

            if (attendanceCount == 0) {
                // 3. 检查这3天是否都在请假
                // 简化逻辑：只要有重叠的请假条，就放过
                // 严谨逻辑：需要计算请假区间覆盖率，这里做个简单版：只要有“通过”的请假条覆盖到了这3天，就算请假
                boolean onLeave = checkLeave(studentId, threeDaysAgo, today);

                if (!onLeave) {
                    // 🚨 触发警报
                    log.warn("发现异常学生: applyId={}, studentId={}", apply.getId(), studentId);

                    // A. 给学生发警告
                    messageService.send(studentId, "【严重警告】实习考勤异常",
                            "系统检测到您已连续3天未打卡，请尽快补卡或联系指导老师，否则将影响实习成绩。");

                    // B. 给所有老师群发报警
                    String alertTitle = "【失联预警】学生考勤异常";
                    String alertContent = "系统检测到学生 (ID: " + studentId + ") 所在的单位 [" + apply.getCompanyName() +
                            "] 连续3天无考勤记录，且未查询到有效请假，请相关老师尽快核实。";

                    for (Long teacherId : teacherIds) {
                        messageService.send(teacherId, alertTitle, alertContent);
                    }
                }
            }
        }
    }

    private boolean checkLeave(Long studentId, LocalDate start, LocalDate end) {
        // 查找所有 status=1 (通过) 且时间有重叠的请假条
        // 重叠条件: leave.start <= check.end && leave.end >= check.start
        Long count = internLeaveMapper.selectCount(new LambdaQueryWrapper<InternLeave>()
                .eq(InternLeave::getStudentId, studentId)
                .eq(InternLeave::getStatus, 1) // Approved
                .le(InternLeave::getStartTime, end.atStartOfDay().plusDays(1)) // 稍微放宽一点截止时间
                .ge(InternLeave::getEndTime, start.atStartOfDay()));
        return count > 0;
    }
}
