package com.xmy.studentwork.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("sys_oper_log")
public class SysOperLog implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String title; // 模块标题
    private Integer businessType; // 业务类型（0其它 1新增 2修改 3删除 4审批 5导出）
    private String method; // 方法名称
    private String requestMethod; // 请求方式
    private String operName; // 操作人员
    private String operUrl; // 请求URL
    private String operIp; // 主机地址
    private String operParam; // 请求参数
    private String jsonResult; // 返回参数
    private Integer status; // 操作状态（0正常 1异常）
    private String errorMsg; // 错误消息
    private LocalDateTime operTime; // 操作时间
    private Long costTime; // 消耗时间(ms)
}
