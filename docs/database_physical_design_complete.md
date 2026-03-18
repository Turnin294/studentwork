#### 3.3.3 数据库物理设计

数据库物理设计是数据库设计的最后阶段，主要任务是确定数据的存储结构、表结构定义、索引设计、约束设计等，以优化数据库性能和保证数据完整性。本系统共设计14张数据表，采用MySQL 8.0数据库，字符集为utf8mb4，存储引擎为InnoDB。以下是各表的详细物理结构设计。

**1. 角色表（sys_role）**

角色表定义系统中的用户角色类型，采用RBAC（基于角色的访问控制）模型。

```sql
CREATE TABLE `sys_role` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL COMMENT '角色名称',
  `code` varchar(50) NOT NULL COMMENT '角色编码',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';
```

**2. 用户表（sys_user）**

用户表是系统的核心基础表，存储所有用户的基本信息和认证信息。

```sql
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL COMMENT '用户名/学号/工号',
  `password` varchar(100) NOT NULL COMMENT '加密密码',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `mobile` varchar(20) DEFAULT NULL COMMENT '手机号',
  `role_id` bigint NOT NULL COMMENT '所属角色ID',
  `status` tinyint DEFAULT '1' COMMENT '状态 1:正常 0:禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint DEFAULT '0' COMMENT '逻辑删除 1:已删',
  `resume_url` varchar(500) DEFAULT NULL COMMENT '简历附件URL',
  `college_name` varchar(100) DEFAULT NULL COMMENT '学院名称',
  `major_name` varchar(100) DEFAULT NULL COMMENT '专业名称',
  `class_name` varchar(100) DEFAULT NULL COMMENT '班级名称',
  `company_code` varchar(50) DEFAULT NULL COMMENT '统一社会信用代码',
  `contact_person` varchar(50) DEFAULT NULL COMMENT '企业联系人',
  `company_address` varchar(255) DEFAULT NULL COMMENT '企业地址',
  `company_longitude` decimal(10,6) DEFAULT NULL COMMENT '企业经度',
  `company_latitude` decimal(10,6) DEFAULT NULL COMMENT '企业纬度',
  `company_desc` text COMMENT '企业简介',
  `license_url` varchar(500) DEFAULT NULL COMMENT '营业执照URL',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
```

**3. 实习岗位表（intern_job）**

实习岗位表存储企业发布的实习岗位信息。

```sql
CREATE TABLE `intern_job` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company_name` varchar(100) NOT NULL COMMENT '公司名称',
  `job_name` varchar(100) NOT NULL COMMENT '岗位名称',
  `intro` text COMMENT '岗位简介/要求',
  `total_count` int DEFAULT '1' COMMENT '招聘人数',
  `applied_count` int DEFAULT '0' COMMENT '已申请人数',
  `deadline` date DEFAULT NULL COMMENT '截止日期',
  `status` tinyint DEFAULT '1' COMMENT '状态 1:招聘中 0:停止',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实习岗位表';
```

**4. 实习申请表（intern_apply）**

实习申请表是系统的核心业务表，记录学生的实习申请全过程。

```sql
CREATE TABLE `intern_apply` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `student_id` bigint NOT NULL COMMENT '申请学生ID',
  `job_id` bigint DEFAULT NULL COMMENT '关联的岗位ID',
  `company_name` varchar(100) NOT NULL COMMENT '实习单位名称',
  `position_name` varchar(50) NOT NULL COMMENT '实习岗位',
  `start_time` datetime DEFAULT NULL COMMENT '计划开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '计划结束时间',
  `contact_person` varchar(50) DEFAULT NULL COMMENT '企业联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `apply_reason` text COMMENT '申请理由',
  `status` tinyint DEFAULT '0' COMMENT '状态 0:申请中 1:导师通过 2:驳回 3:实习中 4:已结束',
  `score` int DEFAULT NULL COMMENT '教师评分',
  `teacher_comment` text COMMENT '教师评语',
  `company_score` int DEFAULT NULL COMMENT '企业评分',
  `company_comment` text COMMENT '企业评语',
  `summary_score` int DEFAULT NULL COMMENT '总结评分',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_student` (`student_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实习申请表';
```

**5. 实习周报表（intern_report）**

实习周报表记录学生在实习过程中提交的周报。

```sql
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
  `deleted` tinyint DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_apply` (`apply_id`),
  KEY `idx_student` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实习周报表';
```

**6. 实习考勤表（intern_attendance）**

实习考勤表记录学生的考勤打卡信息，包括地理位置验证。

```sql
CREATE TABLE `intern_attendance` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `intern_apply_id` bigint NOT NULL COMMENT '关联的实习申请ID',
  `attendance_date` date NOT NULL COMMENT '打卡日期',
  `attendance_time` time NOT NULL COMMENT '打卡时间',
  `address` varchar(255) DEFAULT NULL COMMENT '打卡地址',
  `longitude` decimal(10,6) DEFAULT NULL COMMENT '经度',
  `latitude` decimal(10,6) DEFAULT NULL COMMENT '纬度',
  `status` tinyint DEFAULT '1' COMMENT '状态 1:正常 2:异常',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_date` (`student_id`,`attendance_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实习考勤表';
```

**7. 实习请假表（intern_leave）**

实习请假表记录学生的请假申请及审批信息。

```sql
CREATE TABLE `intern_leave` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `apply_id` bigint NOT NULL COMMENT '关联的实习申请ID',
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `type` tinyint NOT NULL COMMENT '类型 1:病假 2:事假',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `days` int NOT NULL COMMENT '请假天数',
  `reason` text NOT NULL COMMENT '请假原因',
  `status` tinyint DEFAULT '0' COMMENT '状态 0:审核中 1:通过 2:驳回',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `audit_reason` varchar(255) DEFAULT NULL COMMENT '审核意见',
  PRIMARY KEY (`id`),
  KEY `idx_apply` (`apply_id`),
  KEY `idx_student` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实习请假表';
```

**8. 实习变更表（intern_change）**

实习变更表记录学生的实习单位变更申请及审批信息。

```sql
CREATE TABLE `intern_change` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `apply_id` bigint NOT NULL COMMENT '关联的实习申请ID',
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `new_company` varchar(100) NOT NULL COMMENT '新单位名称',
  `new_position` varchar(50) NOT NULL COMMENT '新岗位名称',
  `new_contact` varchar(50) DEFAULT NULL COMMENT '新联系人',
  `new_phone` varchar(20) DEFAULT NULL COMMENT '新联系电话',
  `reason` text NOT NULL COMMENT '变更原因',
  `status` tinyint DEFAULT '0' COMMENT '状态 0:审核中 1:通过 2:驳回',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `audit_reason` varchar(255) DEFAULT NULL COMMENT '审核意见',
  PRIMARY KEY (`id`),
  KEY `idx_apply` (`apply_id`),
  KEY `idx_student` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实习变更申请表';
```

**9. 实习总结表（intern_summary）**

实习总结表存储学生提交的实习总结报告。

```sql
CREATE TABLE `intern_summary` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `apply_id` bigint NOT NULL COMMENT '关联的实习申请ID',
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `content` text COMMENT '总结内容',
  `file_url` varchar(500) DEFAULT NULL COMMENT '附件URL',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实习总结表';
```

**10. 实习协议表（intern_agreement）**

实习协议表管理三方协议的签署流程。

```sql
CREATE TABLE `intern_agreement` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `apply_id` bigint NOT NULL COMMENT '关联的实习申请ID',
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `company_name` varchar(100) DEFAULT NULL COMMENT '公司名称',
  `file_url` varchar(500) NOT NULL COMMENT '协议文件路径',
  `status` tinyint DEFAULT '0' COMMENT '状态 0:待企业确认 1:待学校审核 2:通过 3:驳回',
  `remark` varchar(255) DEFAULT NULL COMMENT '审核/驳回理由',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_apply` (`apply_id`),
  KEY `idx_student` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='三方协议表';
```

**11. 系统消息表（sys_message）**

系统消息表存储发送给用户的个人消息。

```sql
CREATE TABLE `sys_message` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `receiver_id` bigint NOT NULL COMMENT '接收人ID',
  `title` varchar(200) NOT NULL COMMENT '消息标题',
  `content` text NOT NULL COMMENT '消息内容',
  `is_read` tinyint DEFAULT '0' COMMENT '已读状态 0:未读 1:已读',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `deleted` tinyint DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_receiver` (`receiver_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='个人消息表';
```

**12. 系统公告表（sys_notice）**

系统公告表存储系统级的公告信息。

```sql
CREATE TABLE `sys_notice` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(200) NOT NULL COMMENT '公告标题',
  `content` text NOT NULL COMMENT '公告内容',
  `publisher_id` bigint NOT NULL COMMENT '发布人ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统公告表';
```

**13. 系统配置表（sys_config）**

系统配置表存储系统的配置参数，支持动态配置。

```sql
CREATE TABLE `sys_config` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `config_key` varchar(100) NOT NULL COMMENT '配置键',
  `config_value` varchar(500) NOT NULL COMMENT '配置值',
  `config_desc` varchar(255) DEFAULT NULL COMMENT '配置描述',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';
```

**14. 操作日志表（sys_oper_log）**

操作日志表记录用户的操作行为，用于审计和追溯。

```sql
CREATE TABLE `sys_oper_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(50) DEFAULT '' COMMENT '模块标题',
  `business_type` int DEFAULT '0' COMMENT '业务类型',
  `method` varchar(100) DEFAULT '' COMMENT '方法名称',
  `request_method` varchar(10) DEFAULT '' COMMENT '请求方式',
  `oper_name` varchar(50) DEFAULT '' COMMENT '操作人员',
  `oper_url` varchar(255) DEFAULT '' COMMENT '请求URL',
  `oper_ip` varchar(128) DEFAULT '' COMMENT '主机地址',
  `oper_param` varchar(2000) DEFAULT '' COMMENT '请求参数',
  `json_result` varchar(2000) DEFAULT '' COMMENT '返回参数',
  `status` tinyint DEFAULT '0' COMMENT '操作状态 0:正常 1:异常',
  `error_msg` varchar(2000) DEFAULT '' COMMENT '错误消息',
  `oper_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `cost_time` bigint DEFAULT '0' COMMENT '消耗时间(ms)',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志记录';
```

**数据库设计说明：**

（1）存储引擎：所有表均采用InnoDB存储引擎，支持事务处理（ACID特性）、行级锁和崩溃恢复，保证数据一致性和并发性能。

（2）字符集：采用utf8mb4字符集和utf8mb4_unicode_ci排序规则，完全兼容UTF-8编码，支持存储emoji表情符号和特殊字符。

（3）索引设计：主键索引采用自增长策略；唯一索引用于防止数据重复（如username、code、config_key）；普通索引用于加速高频查询字段（如role_id、student_id、status、receiver_id等）；联合唯一索引用于业务约束（如student_id和attendance_date确保每天只能打卡一次）。

（4）约束设计：主键约束保证记录唯一性；非空约束保证关键字段不为空；默认值约束简化数据插入；逻辑删除（deleted字段）代替物理删除，保留数据历史；时间戳字段（create_time、update_time）支持数据追溯和自动更新。

（5）数据类型选择：bigint用于主键和外键，保证大数据量下的唯一性；varchar用于短文本，text用于长文本；int用于整数，tinyint用于状态标识；datetime用于时间记录；decimal(10,6)用于经纬度存储，保证精度。

通过以上数据库物理设计，系统实现了数据的规范化存储、高效查询和安全管理，为系统的稳定运行提供了坚实的数据基础。
