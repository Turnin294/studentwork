package com.xmy.studentwork.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("intern_report")
public class InternReport implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long applyId;

    private Long studentId;

    private String title;

    private String content;

    private String fileUrl;

    private LocalDate startDate;

    private LocalDate endDate;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
