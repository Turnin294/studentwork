package com.xmy.studentwork.service;

import java.math.BigDecimal;

/**
 * 地理编码服务
 */
public interface GeocodingService {

    /**
     * 根据地址获取经纬度
     *
     * @param address 地址
     * @return [经度, 纬度]，如果获取失败返回 null
     */
    BigDecimal[] getLocation(String address);
}
