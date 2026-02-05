package com.xmy.studentwork.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("intern_job")
public class InternJob {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String companyName;

    private String jobName;

    private String intro;

    /**
     * 招聘名额
     */
    private Integer totalCount;

    /**
     * 已申请人数 (冗余统计)
     */
    private Integer appliedCount;

    private LocalDate deadline;

    /**
     * 状态 1:招聘中 0:停止
     */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
