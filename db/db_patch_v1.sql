-- ----------------------------
-- Fix for missing columns in intern_apply table
-- Run this if you encounter "Unknown column 'company_score'"
-- ----------------------------
ALTER TABLE `intern_apply` 
ADD COLUMN `company_score` int DEFAULT NULL COMMENT '企业评分',
ADD COLUMN `company_comment` text COMMENT '企业评语';

-- ----------------------------
-- Reset password for teacher02 (Optional)
-- Default: 123456
-- ----------------------------
-- UPDATE `sys_user` SET `password` = '$2a$10$N.zmdr9k7uOCQb376ye.5.OAo/tQy1t.l.X.0.0.0.0' WHERE `username` = 'teacher02';
