package com.xmy.studentwork.common.util;

import com.xmy.studentwork.entity.InternApply;
import com.xmy.studentwork.service.SysConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 成绩计算工具类
 */
@Component
@RequiredArgsConstructor
public class ScoreCalculator {

    private final SysConfigService sysConfigService;

    /**
     * 计算综合成绩
     */
    public Double calculateTotalScore(InternApply apply) {
        if (apply.getScore() == null && apply.getCompanyScore() == null && apply.getSummaryScore() == null) {
            return null;
        }

        // 从数据库读取权重配置，如果读取失败则使用默认值
        double teacherWeight = sysConfigService.getConfigValueAsDouble("score.weight.teacher", 0.3);
        double companyWeight = sysConfigService.getConfigValueAsDouble("score.weight.company", 0.4);
        double summaryWeight = sysConfigService.getConfigValueAsDouble("score.weight.summary", 0.3);

        double totalScore = (apply.getScore() == null ? 0 : apply.getScore()) * teacherWeight
                + (apply.getCompanyScore() == null ? 0 : apply.getCompanyScore()) * companyWeight
                + (apply.getSummaryScore() == null ? 0 : apply.getSummaryScore()) * summaryWeight;

        return Math.round(totalScore * 100.0) / 100.0;
    }
}
