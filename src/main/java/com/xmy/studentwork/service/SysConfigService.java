package com.xmy.studentwork.service;

import com.xmy.studentwork.entity.dto.ScoreWeightDTO;

public interface SysConfigService {

    /**
     * 根据配置键获取配置值
     */
    String getConfigValue(String configKey);

    /**
     * 根据配置键获取配置值（Double类型）
     */
    Double getConfigValueAsDouble(String configKey, Double defaultValue);

    /**
     * 获取成绩权重配置
     */
    ScoreWeightDTO getScoreWeight();

    /**
     * 更新成绩权重配置
     */
    void updateScoreWeight(ScoreWeightDTO dto);
}
