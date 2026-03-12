package com.xmy.studentwork.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 高德地图配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "amap")
public class AmapProperties {

    /**
     * API Key
     */
    private String apiKey;

    /**
     * 地理编码 API 地址
     */
    private String geocodeUrl;
}
