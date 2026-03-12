package com.xmy.studentwork.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xmy.studentwork.entity.SysConfig;
import com.xmy.studentwork.entity.dto.ScoreWeightDTO;
import com.xmy.studentwork.mapper.SysConfigMapper;
import com.xmy.studentwork.service.SysConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SysConfigServiceImpl implements SysConfigService {

    private final SysConfigMapper sysConfigMapper;

    @Override
    public String getConfigValue(String configKey) {
        SysConfig config = sysConfigMapper.selectOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, configKey));
        return config != null ? config.getConfigValue() : null;
    }

    @Override
    public Double getConfigValueAsDouble(String configKey, Double defaultValue) {
        String value = getConfigValue(configKey);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    @Override
    public ScoreWeightDTO getScoreWeight() {
        ScoreWeightDTO dto = new ScoreWeightDTO();
        dto.setTeacherWeight(getConfigValueAsDouble("score.weight.teacher", 0.3));
        dto.setCompanyWeight(getConfigValueAsDouble("score.weight.company", 0.4));
        dto.setSummaryWeight(getConfigValueAsDouble("score.weight.summary", 0.3));
        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateScoreWeight(ScoreWeightDTO dto) {
        // 校验权重总和是否为1
        double sum = dto.getTeacherWeight() + dto.getCompanyWeight() + dto.getSummaryWeight();
        if (Math.abs(sum - 1.0) > 0.001) {
            throw new IllegalArgumentException("权重总和必须等于1，当前总和为：" + sum);
        }

        // 更新教师权重
        updateConfig("score.weight.teacher", String.valueOf(dto.getTeacherWeight()));
        // 更新企业权重
        updateConfig("score.weight.company", String.valueOf(dto.getCompanyWeight()));
        // 更新总结权重
        updateConfig("score.weight.summary", String.valueOf(dto.getSummaryWeight()));
    }

    private void updateConfig(String configKey, String configValue) {
        SysConfig config = sysConfigMapper.selectOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, configKey));
        if (config != null) {
            config.setConfigValue(configValue);
            sysConfigMapper.updateById(config);
        } else {
            // 如果不存在则创建
            config = new SysConfig();
            config.setConfigKey(configKey);
            config.setConfigValue(configValue);
            sysConfigMapper.insert(config);
        }
    }
}
