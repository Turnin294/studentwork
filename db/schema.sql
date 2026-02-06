-- 数据库初始化脚本

CREATE DATABASE IF NOT EXISTS `studentwork` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `studentwork`;

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL COMMENT '角色名称',
  `code` varchar(50) NOT NULL COMMENT '角色编码 (ROLE_STUDENT, ROLE_TEACHER)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 初始化角色
INSERT INTO `sys_role` (name, code) VALUES ('管理员', 'ROLE_ADMIN');
INSERT INTO `sys_role` (name, code) VALUES ('学生', 'ROLE_STUDENT');
INSERT INTO `sys_role` (name, code) VALUES ('校内导师', 'ROLE_TEACHER');
INSERT INTO `sys_role` (name, code) VALUES ('企业导师', 'ROLE_COMPANY');

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL COMMENT '用户名/学号/工号',
  `password` varchar(100) NOT NULL COMMENT '加密密码',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `mobile` varchar(20) DEFAULT NULL COMMENT '手机号',
  `role_id` bigint NOT NULL COMMENT '所属角色ID',
  `status` tinyint DEFAULT 1 COMMENT '状态 1:正常 0:禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除 1:已删',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 初始化管理员 (密码 admin123 -> BCrypt)
-- $2a$10$7/.. 需替换为真实 BCrypt 加密串，这里暂放占位
INSERT INTO `sys_user` (username, password, real_name, role_id, status) 
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376ye.5.OAo/tQy1t.l.X.0.0.0.0', '系统管理员', 1, 1);

-- ----------------------------
-- Table structure for intern_apply
-- ----------------------------
DROP TABLE IF EXISTS `intern_apply`;
CREATE TABLE `intern_apply` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `student_id` bigint NOT NULL COMMENT '申请学生ID',
  `company_name` varchar(100) NOT NULL COMMENT '实习单位名称',
  `position_name` varchar(50) NOT NULL COMMENT '实习岗位',
  `start_time` datetime DEFAULT NULL COMMENT '计划开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '计划结束时间',
  `contact_person` varchar(50) DEFAULT NULL COMMENT '企业联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `apply_reason` text COMMENT '申请理由',
  `status` tinyint DEFAULT 0 COMMENT '状态 0:申请中 1:导师通过 2:驳回 3:实习中 4:已结束',
  `score` int DEFAULT NULL COMMENT '实习成绩',
  `teacher_comment` text COMMENT '教师评语',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_student` (`student_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实习申请表';

-- ----------------------------
-- Table structure for intern_report
-- ----------------------------
DROP TABLE IF EXISTS `intern_report`;
CREATE TABLE `intern_report` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `apply_id` bigint NOT NULL COMMENT '关联的实习申请ID',
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `title` varchar(100) NOT NULL COMMENT '周报标题',
  `content` text NOT NULL COMMENT '周报内容',
  `file_url` varchar(500) DEFAULT NULL COMMENT '周报附件URL',
  `start_date` date DEFAULT NULL COMMENT '周开始日期',
  `end_date` date DEFAULT NULL COMMENT '周结束日期',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_apply` (`apply_id`),
  KEY `idx_student` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实习周报表';

-- ----------------------------
-- Table structure for intern_job
-- ----------------------------
DROP TABLE IF EXISTS `intern_job`;
CREATE TABLE `intern_job` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company_name` varchar(100) NOT NULL COMMENT '公司名称',
  `job_name` varchar(100) NOT NULL COMMENT '岗位名称',
  `intro` text COMMENT '岗位简介/要求',
  `total_count` int DEFAULT 1 COMMENT '招聘人数',
  `applied_count` int DEFAULT 0 COMMENT '已申请人数',
  `deadline` date DEFAULT NULL COMMENT '截止日期',
  `status` tinyint DEFAULT 1 COMMENT '状态 1:招聘中 0:停止',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实习岗位表';

ADD COLUMN `job_id` bigint DEFAULT NULL COMMENT '关联的岗位ID';

-- ----------------------------
-- Table structure for sys_notice
-- ----------------------------
DROP TABLE IF EXISTS `sys_notice`;
CREATE TABLE `sys_notice` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(200) NOT NULL COMMENT '公告标题',
  `content` text NOT NULL COMMENT '公告内容',
  `publisher_id` bigint NOT NULL COMMENT '发布人ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统公告表';

-- ----------------------------
-- Table structure for sys_message
-- ----------------------------
DROP TABLE IF EXISTS `sys_message`;
CREATE TABLE `sys_message` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `receiver_id` bigint NOT NULL COMMENT '接收人ID',
  `title` varchar(200) NOT NULL COMMENT '消息标题',
  `content` text NOT NULL COMMENT '消息内容',
  `is_read` tinyint DEFAULT 0 COMMENT '已读状态 0:未读 1:已读',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `deleted` tinyint DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_receiver` (`receiver_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='个人消息表';

-- ----------------------------
-- Table structure for intern_attendance
-- ----------------------------
DROP TABLE IF EXISTS `intern_attendance`;
CREATE TABLE `intern_attendance` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `intern_apply_id` bigint NOT NULL COMMENT '关联的实习申请ID',
  `attendance_date` date NOT NULL COMMENT '打卡日期',
  `attendance_time` time NOT NULL COMMENT '打卡时间',
  `address` varchar(255) DEFAULT NULL COMMENT '打卡地址',
  `longitude` decimal(10,6) DEFAULT NULL COMMENT '经度',
  `latitude` decimal(10,6) DEFAULT NULL COMMENT '纬度',
  `status` tinyint DEFAULT 1 COMMENT '状态 1:正常 2:异常',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_date` (`student_id`,`attendance_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='实习考勤表';

-- ----------------------------
-- Table structure for intern_change
-- ----------------------------
DROP TABLE IF EXISTS `intern_change`;
CREATE TABLE `intern_change` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `apply_id` bigint NOT NULL COMMENT '关联的实习申请ID',
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `new_company` varchar(100) NOT NULL COMMENT '新单位名称',
  `new_position` varchar(50) NOT NULL COMMENT '新岗位名称',
  `new_contact` varchar(50) DEFAULT NULL COMMENT '新联系人',
  `new_phone` varchar(20) DEFAULT NULL COMMENT '新联系电话',
  `reason` text NOT NULL COMMENT '变更原因',
  `status` tinyint DEFAULT 0 COMMENT '状态 0:审核中 1:通过 2:驳回',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `audit_reason` varchar(255) DEFAULT NULL COMMENT '审核意见',
  PRIMARY KEY (`id`),
  KEY `idx_apply` (`apply_id`),
  KEY `idx_student` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实习变更申请表';

-- ----------------------------
-- Table structure for intern_leave
-- ----------------------------
DROP TABLE IF EXISTS `intern_leave`;
CREATE TABLE `intern_leave` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `apply_id` bigint NOT NULL COMMENT '关联的实习申请ID',
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `type` tinyint NOT NULL COMMENT '类型 1:病假 2:事假',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `days` int NOT NULL COMMENT '请假天数',
  `reason` text NOT NULL COMMENT '请假原因',
  `status` tinyint DEFAULT 0 COMMENT '状态 0:审核中 1:通过 2:驳回',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `audit_reason` varchar(255) DEFAULT NULL COMMENT '审核意见',
  PRIMARY KEY (`id`),
  KEY `idx_apply` (`apply_id`),
  KEY `idx_student` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实习请假表';

-- ----------------------------
-- Table structure for intern_agreement
-- ----------------------------
DROP TABLE IF EXISTS `intern_agreement`;
CREATE TABLE `intern_agreement` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `apply_id` bigint NOT NULL COMMENT '关联的实习申请ID',
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `company_name` varchar(100) DEFAULT NULL COMMENT '公司名称',
  `file_url` varchar(500) NOT NULL COMMENT '协议文件路径',
  `status` tinyint DEFAULT 0 COMMENT '状态 0:待企业确认 1:待学校审核 2:通过 3:驳回',
  `remark` varchar(255) DEFAULT NULL COMMENT '审核/驳回理由',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_apply` (`apply_id`),
  KEY `idx_student` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='三方协议表';

-- ----------------------------
-- Table structure for sys_oper_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_oper_log`;
CREATE TABLE `sys_oper_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(50) DEFAULT '' COMMENT '模块标题',
  `business_type` int DEFAULT 0 COMMENT '业务类型',
  `method` varchar(100) DEFAULT '' COMMENT '方法名称',
  `request_method` varchar(10) DEFAULT '' COMMENT '请求方式',
  `oper_name` varchar(50) DEFAULT '' COMMENT '操作人员',
  `oper_url` varchar(255) DEFAULT '' COMMENT '请求URL',
  `oper_ip` varchar(128) DEFAULT '' COMMENT '主机地址',
  `oper_param` varchar(2000) DEFAULT '' COMMENT '请求参数',
  `json_result` varchar(2000) DEFAULT '' COMMENT '返回参数',
  `status` tinyint DEFAULT 0 COMMENT '操作状态 0:正常 1:异常',
  `error_msg` varchar(2000) DEFAULT '' COMMENT '错误消息',
  `oper_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `cost_time` bigint DEFAULT 0 COMMENT '消耗时间(ms)',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志记录';
