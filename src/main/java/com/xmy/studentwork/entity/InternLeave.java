package com.xmy.studentwork.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("intern_leave")
public class InternLeave {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long applyId;

    private Long studentId;

    /**
     * 类型 1:病假 2:事假
     */
    private Integer type;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer days;

    private String reason;

    /**
     * 状态 0:审核中 1:通过 2:驳回
     */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime auditTime;

    private String auditReason;
}
