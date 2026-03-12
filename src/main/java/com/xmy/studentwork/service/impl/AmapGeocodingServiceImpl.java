package com.xmy.studentwork.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.xmy.studentwork.config.AmapProperties;
import com.xmy.studentwork.service.GeocodingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 高德地图地理编码服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AmapGeocodingServiceImpl implements GeocodingService {

    private final AmapProperties amapProperties;
    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public BigDecimal[] getLocation(String address) {
        if (address == null || address.isBlank()) {
            return null;
        }

        try {
            // URL 编码地址
            String encodedAddress = URLEncoder.encode(address, StandardCharsets.UTF_8);

            // 构建请求 URL
            String url = String.format("%s?key=%s&address=%s",
                    amapProperties.getGeocodeUrl(),
                    amapProperties.getApiKey(),
                    encodedAddress);

            log.info("调用高德地图API: address={}", address);

            // 发送请求
            String response = restTemplate.getForObject(url, String.class);

            // 解析响应
            JSONObject jsonObject = JSON.parseObject(response);
            String status = jsonObject.getString("status");

            if (!"1".equals(status)) {
                log.warn("高德地图API调用失败: {}", jsonObject.getString("info"));
                return null;
            }

            JSONArray geocodes = jsonObject.getJSONArray("geocodes");
            if (geocodes == null || geocodes.isEmpty()) {
                log.warn("未找到地址对应的经纬度: {}", address);
                return null;
            }

            // 获取第一个结果的经纬度
            JSONObject firstResult = geocodes.getJSONObject(0);
            String location = firstResult.getString("location");

            if (location == null || location.isBlank()) {
                return null;
            }

            // 解析经纬度 "116.397128,39.916527"
            String[] parts = location.split(",");
            if (parts.length != 2) {
                return null;
            }

            BigDecimal longitude = new BigDecimal(parts[0]);
            BigDecimal latitude = new BigDecimal(parts[1]);

            log.info("地址解析成功: {} -> 经度={}, 纬度={}", address, longitude, latitude);

            return new BigDecimal[]{longitude, latitude};

        } catch (Exception e) {
            log.error("调用高德地图API异常: address={}", address, e);
            return null;
        }
    }
}
