-- 测试账号初始化脚本
-- 密码都是 123456（BCrypt加密后）

-- 1. 清空现有测试数据（可选，谨慎使用）
-- DELETE FROM sys_user WHERE username LIKE 'test%';

-- 2. 插入测试账号
INSERT INTO sys_user (username, password, real_name, mobile, role_id, status, create_time) VALUES
-- 管理员
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', '13800000000', 1, 1, NOW()),

-- 教师
('teacher01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李老师', '13800000001', 2, 1, NOW()),
('teacher02', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王老师', '13800000002', 2, 1, NOW()),

-- 学生
('2021001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张三', '13900000001', 3, 1, NOW()),
('2021002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李四', '13900000002', 3, 1, NOW()),
('2021003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王五', '13900000003', 3, 1, NOW()),

-- 企业
('company01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '腾讯科技', '13800001000', 4, 1, NOW()),
('company02', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '阿里巴巴', '13800001001', 4, 1, NOW()),
('company03', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '字节跳动', '13800001002', 4, 1, NOW());

-- 3. 更新企业信息（包含地址，系统会自动获取经纬度）
UPDATE sys_user SET
    company_code = '91110000600000000A',
    contact_person = '张经理',
    company_address = '北京市海淀区中关村大街1号',
    company_desc = '互联网科技公司',
    company_longitude = 116.310316,
    company_latitude = 39.989072
WHERE username = 'company01';

UPDATE sys_user SET
    company_code = '91330000000000000B',
    contact_person = '李经理',
    company_address = '浙江省杭州市余杭区文一西路969号',
    company_desc = '电子商务公司',
    company_longitude = 120.036954,
    company_latitude = 30.279851
WHERE username = 'company02';

UPDATE sys_user SET
    company_code = '91110000MA000000C',
    contact_person = '王经理',
    company_address = '北京市海淀区知春路甲48号',
    company_desc = '互联网科技公司',
    company_longitude = 116.339303,
    company_latitude = 39.978611
WHERE username = 'company03';

-- 4. 更新学生信息
UPDATE sys_user SET
    college_name = '计算机学院',
    major_name = '软件工程',
    class_name = '软工2213'
WHERE username IN ('2021001', '2021002', '2021003');

-- 5. 插入测试岗位
INSERT INTO intern_job (company_name, job_name, intro, total_count, applied_count, deadline, status, create_time) VALUES
('腾讯科技', 'Java开发实习生', '负责后端服务开发，要求熟悉Spring Boot框架', 5, 0, '2026-06-30', 1, NOW()),
('腾讯科技', '前端开发实习生', '负责前端页面开发，要求熟悉Vue3框架', 3, 0, '2026-06-30', 1, NOW()),
('阿里巴巴', 'Python开发实习生', '负责数据处理和分析，要求熟悉Python', 4, 0, '2026-07-15', 1, NOW()),
('字节跳动', '测试工程师实习生', '负责软件测试工作，要求细心负责', 2, 0, '2026-06-20', 1, NOW());

-- 6. 查看测试账号
SELECT id, username, real_name, mobile, role_id, status FROM sys_user WHERE username IN ('admin', 'teacher01', '2021001', 'company01');

-- 7. 查看测试岗位
SELECT id, company_name, job_name, total_count, deadline, status FROM intern_job;
