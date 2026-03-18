字段名,类型,长度,允许空,默认值,说明
id,bigint,否,AUTO_INCREMENT,角色ID，主键 
name,varchar,50,否,角色名称 
code,varchar,50,否,角色编码（ROLE_ADMIN/ROLE_STUDENT/ROLE_TEACHER/ROLE_COMPANY） 
create_time,datetime,是,CURRENT_TIMESTAMP,创建时间 

**2. 用户表（sys_user）**

用户表是系统的核心基础表，存储所有用户的基本信息和认证信息。采用单表设计，通过role_id关联角色表，通过不同字段区分学生、教师、企业、管理员四类用户。

 字段名  类型  长度  允许空  默认值  说明 

 id  bigint    否  AUTO_INCREMENT  用户ID，主键 
 username  varchar  50  否    用户名/学号/工号，唯一索引 
 password  varchar  100  否    密码（BCrypt加密） 
 real_name  varchar  50  是  NULL  真实姓名 
 mobile  varchar  20  是  NULL  手机号 
 role_id  bigint    否    角色ID，外键关联sys_role 
 status  tinyint    是  1  状态（1:正常 0:禁用） 
 create_time  datetime    是  CURRENT_TIMESTAMP  创建时间 
 update_time  datetime    是  CURRENT_TIMESTAMP  更新时间，自动更新 
 deleted  tinyint    是  0  逻辑删除标记（1:已删除 0:未删除） 
 resume_url  varchar  500  是  NULL  简历附件URL（学生专属） 
 college_name  varchar  100  是  NULL  学院名称（学生专属） 
 major_name  varchar  100  是  NULL  专业名称（学生专属） 
 class_name  varchar  100  是  NULL  班级名称（学生专属） 
 company_code  varchar  50  是  NULL  统一社会信用代码（企业专属） 
 contact_person  varchar  50  是  NULL  企业联系人（企业专属） 
 company_address  varchar  255  是  NULL  企业地址（企业专属） 
 company_longitude  decimal  10,6  是  NULL  企业经度（企业专属） 
 company_latitude  decimal  10,6  是  NULL  企业纬度（企业专属） 
 company_desc  text    是  NULL  企业简介（企业专属） 
 license_url  varchar  500  是  NULL  营业执照URL（企业专属） 

**3. 实习岗位表（intern_job）**

实习岗位表存储企业发布的实习岗位信息，支持岗位的发布、修改、关闭等操作。

 字段名  类型  长度  允许空  默认值  说明 

 id  bigint    否  AUTO_INCREMENT  岗位ID，主键 
 company_name  varchar  100  否    公司名称 
 job_name  varchar  100  否    岗位名称 
 intro  text    是  NULL  岗位简介/要求 
 total_count  int    是  1  招聘人数 
 applied_count  int    是  0  已申请人数 
 deadline  date    是  NULL  截止日期 
 status  tinyint    是  1  状态（1:招聘中 0:已停止） 
 create_time  datetime    是  CURRENT_TIMESTAMP  创建时间 
 update_time  datetime    是  CURRENT_TIMESTAMP  更新时间，自动更新 
 deleted  tinyint    是  0  逻辑删除标记 

**4. 实习申请表（intern_apply）**

实习申请表是系统的核心业务表，记录学生的实习申请全过程，包括申请、审批、实习、评价、结束等各个阶段的信息。

 字段名  类型  长度  允许空  默认值  说明 

 id  bigint    否  AUTO_INCREMENT  申请ID，主键 
 student_id  bigint    否    学生ID，外键关联sys_user 
 job_id  bigint    是  NULL  岗位ID，外键关联intern_job 
 company_name  varchar  100  否    实习单位名称 
 position_name  varchar  50  否    实习岗位名称 
 start_time  datetime    是  NULL  计划开始时间 
 end_time  datetime    是  NULL  计划结束时间 
 contact_person  varchar  50  是  NULL  企业联系人 
 contact_phone  varchar  20  是  NULL  联系电话 
 apply_reason  text    是  NULL  申请理由 
 status  tinyint    是  0  状态（0:申请中 1:导师通过 2:驳回 3:实习中 4:已结束） 
 score  int    是  NULL  教师评分（0100） 
 teacher_comment  text    是  NULL  教师评语 
 company_score  int    是  NULL  企业评分（0100） 
 company_comment  text    是  NULL  企业评语 
 summary_score  int    是  NULL  总结评分（0100） 
 create_time  datetime    是  CURRENT_TIMESTAMP  创建时间 
 update_time  datetime    是  CURRENT_TIMESTAMP  更新时间，自动更新 
 deleted  tinyint    是  0  逻辑删除标记 

说明：综合成绩通过计算得出，公式为：综合成绩 = 教师评分×30% + 企业评分×40% + 总结评分×30%（权重可通过sys_config表动态配置）。

**5. 实习周报表（intern_report）**

实习周报表记录学生在实习过程中提交的周报，支持附件上传。

 字段名  类型  长度  允许空  默认值  说明 

 id  bigint    否  AUTO_INCREMENT  周报ID，主键 
 apply_id  bigint    否    关联的实习申请ID 
 student_id  bigint    否    学生ID 
 title  varchar  100  否    周报标题 
 content  text    否    周报内容 
 file_url  varchar  500  是  NULL  周报附件URL 
 start_date  date    是  NULL  周开始日期 
 end_date  date    是  NULL  周结束日期 
 create_time  datetime    是  CURRENT_TIMESTAMP  创建时间 
 update_time  datetime    是  CURRENT_TIMESTAMP  更新时间，自动更新 
 deleted  tinyint    是  0  逻辑删除标记 

**6. 实习考勤表（intern_attendance）**

实习考勤表记录学生的考勤打卡信息，包括打卡时间、地理位置等，用于验证打卡真实性。

 字段名  类型  长度  允许空  默认值  说明 

 id  bigint    否  AUTO_INCREMENT  考勤ID，主键 
 student_id  bigint    否    学生ID 
 intern_apply_id  bigint    否    关联的实习申请ID 
 attendance_date  date    否    打卡日期 
 attendance_time  time    否    打卡时间 
 address  varchar  255  是  NULL  打卡地址 
 longitude  decimal  10,6  是  NULL  打卡经度 
 latitude  decimal  10,6  是  NULL  打卡纬度 
 status  tinyint    是  1  状态（1:正常 2:异常） 
 create_time  datetime    是  CURRENT_TIMESTAMP  创建时间 

说明：系统通过Haversine公式计算打卡位置与企业位置的距离，判断是否在500米范围内，超出范围则标记为异常。

**7. 实习请假表（intern_leave）**

实习请假表记录学生的请假申请及审批信息。

 字段名  类型  长度  允许空  默认值  说明 

 id  bigint    否  AUTO_INCREMENT  请假ID，主键 
 apply_id  bigint    否    关联的实习申请ID 
 student_id  bigint    否    学生ID 
 type  tinyint    否    类型（1:病假 2:事假） 
 start_time  datetime    否    开始时间 
 end_time  datetime    否    结束时间 
 days  int    否    请假天数 
 reason  text    否    请假原因 
 status  tinyint    是  0  状态（0:审核中 1:通过 2:驳回） 
 create_time  datetime    是  CURRENT_TIMESTAMP  创建时间 
 audit_time  datetime    是  NULL  审核时间 
 audit_reason  varchar  255  是  NULL  审核意见 

**8. 实习变更表（intern_change）**

实习变更表记录学生的实习单位变更申请及审批信息。

 字段名  类型  长度  允许空  默认值  说明 

 id  bigint    否  AUTO_INCREMENT  变更ID，主键 
 apply_id  bigint    否    关联的实习申请ID 
 student_id  bigint    否    学生ID 
 new_company  varchar  100  否    新单位名称 
 new_position  varchar  50  否    新岗位名称 
 new_contact  varchar  50  是  NULL  新联系人 
 new_phone  varchar  20  是  NULL  新联系电话 
 reason  text    否    变更原因 
 status  tinyint    是  0  状态（0:审核中 1:通过 2:驳回） 
 create_time  datetime    是  CURRENT_TIMESTAMP  创建时间 
 audit_time  datetime    是  NULL  审核时间 
 audit_reason  varchar  255  是  NULL  审核意见 

**9. 实习总结表（intern_summary）**

实习总结表存储学生提交的实习总结报告。

 字段名  类型  长度  允许空  默认值  说明 

 id  bigint    否  AUTO_INCREMENT  总结ID，主键 
 apply_id  bigint    否    关联的实习申请ID 
 student_id  bigint    否    学生ID 
 content  text    是  NULL  总结内容 
 file_url  varchar  500  是  NULL  附件URL 
 create_time  datetime    是  CURRENT_TIMESTAMP  创建时间 
 update_time  datetime    是  CURRENT_TIMESTAMP  更新时间，自动更新 
 deleted  tinyint    是  0  逻辑删除标记 

**10. 实习协议表（intern_agreement）**

实习协议表管理三方协议的签署流程。

 字段名  类型  长度  允许空  默认值  说明 

 id  bigint    否  AUTO_INCREMENT  协议ID，主键 
 apply_id  bigint    否    关联的实习申请ID 
 student_id  bigint    否    学生ID 
 company_name  varchar  100  是  NULL  公司名称 
 file_url  varchar  500  否    协议文件路径 
 status  tinyint    是  0  状态（0:待企业确认 1:待学校审核 2:通过 3:驳回） 
 remark  varchar  255  是  NULL  审核/驳回理由 
 create_time  datetime    是  CURRENT_TIMESTAMP  创建时间 
 update_time  datetime    是  CURRENT_TIMESTAMP  更新时间，自动更新 
 deleted  tinyint    是  0  逻辑删除标记 

**11. 系统消息表（sys_message）**

系统消息表存储发送给用户的个人消息，支持消息的已读/未读状态管理。

 字段名  类型  长度  允许空  默认值  说明 

 id  bigint    否  AUTO_INCREMENT  消息ID，主键 
 receiver_id  bigint    否    接收人ID 
 title  varchar  200  否    消息标题 
 content  text    否    消息内容 
 is_read  tinyint    是  0  已读状态（0:未读 1:已读） 
 create_time  datetime    是  CURRENT_TIMESTAMP  创建时间 
 deleted  tinyint    是  0  逻辑删除标记 

**12. 系统公告表（sys_notice）**

系统公告表存储系统级的公告信息，所有用户可见。

 字段名  类型  长度  允许空  默认值  说明 

 id  bigint    否  AUTO_INCREMENT  公告ID，主键 
 title  varchar  200  否    公告标题 
 content  text    否    公告内容 
 publisher_id  bigint    否    发布人ID 
 create_time  datetime    是  CURRENT_TIMESTAMP  创建时间 
 update_time  datetime    是  CURRENT_TIMESTAMP  更新时间，自动更新 
 deleted  tinyint    是  0  逻辑删除标记 

**13. 系统配置表（sys_config）**

系统配置表存储系统的配置参数，支持动态配置，无需修改代码。

 字段名  类型  长度  允许空  默认值  说明 

 id  bigint    否  AUTO_INCREMENT  配置ID，主键 
 config_key  varchar  100  否    配置键，唯一索引 
 config_value  varchar  500  否    配置值 
 config_desc  varchar  255  是  NULL  配置描述 
 create_time  datetime    是  CURRENT_TIMESTAMP  创建时间 
 update_time  datetime    是  CURRENT_TIMESTAMP  更新时间，自动更新 

说明：系统预设配置项包括：
 score.weight.teacher：教师评分权重（默认0.3）
 score.weight.company：企业评分权重（默认0.4）
 score.weight.summary：总结评分权重（默认0.3）
 attendance.alert.days：考勤预警天数（默认3天）

**14. 操作日志表（sys_oper_log）**

操作日志表记录用户的操作行为，用于审计和追溯。

 字段名  类型  长度  允许空  默认值  说明 

 id  bigint    否  AUTO_INCREMENT  日志ID，主键 
 title  varchar  50  是  ''  模块标题 
 business_type  int    是  0  业务类型 
 method  varchar  100  是  ''  方法名称 
 request_method  varchar  10  是  ''  请求方式（GET/POST/PUT/DELETE） 
 oper_name  varchar  50  是  ''  操作人员 
 oper_url  varchar  255  是  ''  请求URL 
 oper_ip  varchar  128  是  ''  主机地址 
 oper_param  varchar  2000  是  ''  请求参数 
 json_result  varchar  2000  是  ''  返回参数 
 status  tinyint    是  0  操作状态（0:正常 1:异常） 
 error_msg  varchar  2000  是  ''  错误消息 
 oper_time  datetime    是  CURRENT_TIMESTAMP  操作时间 
 cost_time  bigint    是  0  消耗时间（毫秒） 

#### 3.3.3 数据库物理设计

数据库物理设计是数据库设计的最后阶段，主要任务是确定数据的存储结构、索引设计、约束设计等，以优化数据库性能和保证数据完整性。

**1. 存储引擎选择**

本系统所有数据表均采用InnoDB存储引擎。InnoDB是MySQL的默认存储引擎，具有以下优势：
 支持事务处理（ACID特性），保证数据一致性
 支持行级锁，提高并发性能
 支持外键约束，保证数据完整性
 支持崩溃恢复，提高数据安全性
 支持MVCC（多版本并发控制），提高读写并发性能

**2. 字符集和排序规则**

数据库字符集：utf8mb4
排序规则：utf8mb4_unicode_ci

选择utf8mb4字符集的原因：
 完全兼容UTF8编码
 支持存储emoji表情符号
 支持存储生僻字和特殊符号
 是MySQL 8.0推荐的字符集

**3. 索引设计**

索引是提高数据库查询性能的关键。本系统根据业务查询需求，设计了以下索引：

（1）主键索引
 所有表的id字段均为主键，自动创建主键索引（PRIMARY KEY）
 主键采用自增长策略，保证唯一性和顺序性

（2）唯一索引
 sys_role.code：角色编码唯一索引（uk_code）
 sys_user.username：用户名唯一索引（uk_username）
 sys_config.config_key：配置键唯一索引（uk_config_key）
 intern_attendance(student_id, attendance_date)：学生每天只能打卡一次（uk_student_date）

（3）普通索引
 sys_user.role_id：用户角色索引（idx_role），加速角色查询
 intern_apply.student_id：学生申请索引（idx_student），加速学生申请查询
 intern_apply.status：申请状态索引（idx_status），加速状态筛选
 intern_report.apply_id：周报申请索引（idx_apply），加速周报查询
 intern_report.student_id：周报学生索引（idx_student），加速学生周报查询
 intern_attendance.student_id：考勤学生索引（idx_student），加速考勤查询
 intern_attendance.intern_apply_id：考勤申请索引（idx_apply），加速申请考勤查询
 intern_leave.apply_id：请假申请索引（idx_apply），加速请假查询
 intern_leave.student_id：请假学生索引（idx_student），加速学生请假查询
 intern_change.apply_id：变更申请索引（idx_apply），加速变更查询
 intern_change.student_id：变更学生索引（idx_student），加速学生变更查询
 intern_agreement.apply_id：协议申请索引（idx_apply），加速协议查询
 intern_agreement.student_id：协议学生索引（idx_student），加速学生协议查询
 sys_message.receiver_id：消息接收人索引（idx_receiver），加速消息查询

**4. 约束设计**

（1）主键约束（PRIMARY KEY）
 所有表的id字段均设置主键约束，保证记录唯一性

（2）非空约束（NOT NULL）
 关键字段设置非空约束，如username、password、role_id等
 业务必填字段设置非空约束，如company_name、position_name等

（3）默认值约束（DEFAULT）
 status字段默认值为1（正常状态）
 deleted字段默认值为0（未删除）
 create_time字段默认值为CURRENT_TIMESTAMP（当前时间）
 update_time字段默认值为CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP（自动更新）

（4）唯一约束（UNIQUE）
 sys_role.code：角色编码唯一
 sys_user.username：用户名唯一
 sys_config.config_key：配置键唯一
 intern_attendance(student_id, attendance_date)：学生每天只能打卡一次

（5）外键约束
本系统采用逻辑外键而非物理外键。原因如下：
 物理外键会降低数据库性能，影响插入、更新、删除操作
 物理外键会增加数据库维护复杂度
 通过应用层代码保证数据完整性，更加灵活

逻辑外键关系：
 sys_user.role_id → sys_role.id
 intern_apply.student_id → sys_user.id
 intern_apply.job_id → intern_job.id
 intern_report.apply_id → intern_apply.id
 intern_report.student_id → sys_user.id
 intern_attendance.student_id → sys_user.id
 intern_attendance.intern_apply_id → intern_apply.id
 intern_leave.apply_id → intern_apply.id
 intern_leave.student_id → sys_user.id
 intern_change.apply_id → intern_apply.id
 intern_change.student_id → sys_user.id
 intern_summary.apply_id → intern_apply.id
 intern_summary.student_id → sys_user.id
 intern_agreement.apply_id → intern_apply.id
 intern_agreement.student_id → sys_user.id
 sys_message.receiver_id → sys_user.id
 sys_notice.publisher_id → sys_user.id

**5. 分区设计**

考虑到系统初期数据量不大，暂不采用分区设计。当操作日志表（sys_oper_log）数据量超过1000万条时，可考虑按时间范围分区（RANGE分区），例如按月分区，提高查询和维护效率。

**6. 数据库优化策略**

（1）查询优化
 避免使用SELECT *，只查询需要的字段
 合理使用索引，避免全表扫描
 使用LIMIT限制返回结果数量
 使用JOIN代替子查询，提高查询效率

（2）写入优化
 批量插入使用INSERT INTO ... VALUES (...), (...), (...)语法
 合理使用事务，减少锁竞争
 避免在高峰期执行大批量更新操作

（3）存储优化
 使用逻辑删除（deleted字段）代替物理删除，保留数据历史
 定期归档历史数据，减少主表数据量
 合理设置字段类型和长度，避免浪费存储空间

（4）缓存优化
 使用Redis缓存热点数据，如用户信息、角色信息、系统配置等
 设置合理的缓存过期时间，避免缓存雪崩
 使用缓存预热策略，提高系统启动速度

通过以上数据库设计，系统实现了数据的规范化存储、高效查询和安全管理，为系统的稳定运行提供了坚实的数据基础。
