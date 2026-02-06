package com.xmy.studentwork.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("intern_agreement")
public class InternAgreement {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long applyId;
    private Long studentId;
    private String companyName;
    private String fileUrl;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String studentName;

    /**
     * 状态 0:待企业确认 1:待学校审核 2:通过 3:驳回
     */
    private Integer status;
    private String remark;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
