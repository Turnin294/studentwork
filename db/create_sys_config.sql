-- 创建系统配置表
CREATE TABLE IF NOT EXISTS sys_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value VARCHAR(500) NOT NULL COMMENT '配置值',
    config_desc VARCHAR(200) COMMENT '配置描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 插入成绩权重配置（默认值：教师30%、企业40%、总结30%）
INSERT INTO sys_config (config_key, config_value, config_desc) VALUES
('score.weight.teacher', '0.3', '教师评分权重'),
('score.weight.company', '0.4', '企业评分权重'),
('score.weight.summary', '0.3', '实习总结评分权重');
