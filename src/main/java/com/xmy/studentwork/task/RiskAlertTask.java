package com.xmy.studentwork.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xmy.studentwork.entity.InternApply;
import com.xmy.studentwork.entity.InternAttendance;
import com.xmy.studentwork.entity.InternLeave;
import com.xmy.studentwork.entity.InternReport;
import com.xmy.studentwork.mapper.InternApplyMapper;
import com.xmy.studentwork.mapper.InternAttendanceMapper;
import com.xmy.studentwork.mapper.InternLeaveMapper;
import com.xmy.studentwork.mapper.InternReportMapper;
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
    private final InternReportMapper internReportMapper;
    private final MessageService messageService;
    private final UserMapper userMapper;

    /**
     * 每天凌晨 1:00 执行
     * 自动将过期的实习状态转为"已结束"
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void autoFinishExpiredInternships() {
        log.info("开始执行实习状态自动转换...");

        LocalDate today = LocalDate.now();

        // 查找所有状态为"实习中"且结束时间已过的申请
        List<InternApply> expiredList = internApplyMapper.selectList(new LambdaQueryWrapper<InternApply>()
                .eq(InternApply::getStatus, 3) // 3:实习中
                .lt(InternApply::getEndTime, today.atStartOfDay()));

        if (expiredList.isEmpty()) {
            log.info("没有需要自动结束的实习");
            return;
        }

        for (InternApply apply : expiredList) {
            apply.setStatus(4); // 4:已结束
            internApplyMapper.updateById(apply);
            log.info("自动结束实习: applyId={}, studentId={}, companyName={}",
                    apply.getId(), apply.getStudentId(), apply.getCompanyName());

            // 发送通知给学生
            messageService.send(apply.getStudentId(), "实习状态更新",
                    "您在 [" + apply.getCompanyName() + "] 的实习已到期，系统已自动将状态更新为\"已结束\"。请及时提交实习总结。");
        }

        log.info("实习状态自动转换完成，共处理 {} 条记录", expiredList.size());
    }

    /**
     * 每天凌晨 1:30 执行
     * 检查超过7天未提交周报的学生
     */
    @Scheduled(cron = "0 30 1 * * ?")
    public void checkWeeklyReportAlert() {
        log.info("开始执行周报未提交预警...");

        // 获取所有实习中的申请
        List<InternApply> interningList = internApplyMapper.selectList(new LambdaQueryWrapper<InternApply>()
                .eq(InternApply::getStatus, 3)); // 3:实习中

        if (interningList.isEmpty()) {
            return;
        }

        LocalDate today = LocalDate.now();
        LocalDate sevenDaysAgo = today.minusDays(7);

        for (InternApply apply : interningList) {
            Long studentId = apply.getStudentId();

            // 查询最近7天是否有提交周报
            Long reportCount = internReportMapper.selectCount(new LambdaQueryWrapper<InternReport>()
                    .eq(InternReport::getStudentId, studentId)
                    .eq(InternReport::getApplyId, apply.getId())
                    .ge(InternReport::getCreateTime, sevenDaysAgo.atStartOfDay()));

            if (reportCount == 0) {
                // 超过7天未提交周报，发送预警
                log.warn("发现周报未提交学生: applyId={}, studentId={}", apply.getId(), studentId);

                // 给学生发送提醒
                messageService.send(studentId, "【周报提醒】请及时提交实习周报",
                        "系统检测到您已超过7天未提交实习周报，请尽快登录系统提交本周工作总结，以免影响实习成绩。");

                // 给指导教师发送通知
                if (apply.getStudentId() != null) {
                    List<Long> teacherIds = userMapper.selectUserIdsByRoleCode("ROLE_TEACHER");
                    for (Long teacherId : teacherIds) {
                        messageService.send(teacherId, "【学生周报提醒】",
                                "学生 (ID: " + studentId + ") 在 [" + apply.getCompanyName() + "] 实习已超过7天未提交周报，请关注。");
                    }
                }
            }
        }

        log.info("周报未提交预警检查完成");
    }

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
