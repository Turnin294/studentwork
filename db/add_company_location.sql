-- 为企业用户添加经纬度字段，用于考勤地理位置验证
ALTER TABLE sys_user
ADD COLUMN company_longitude DECIMAL(10, 7) COMMENT '企业经度' AFTER company_address,
ADD COLUMN company_latitude DECIMAL(10, 7) COMMENT '企业纬度' AFTER company_longitude;

-- 示例：更新一些测试数据（可选）
-- UPDATE sys_user SET company_longitude = 116.397128, company_latitude = 39.916527 WHERE id = 1;
