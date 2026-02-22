package com.xmy.studentwork.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("intern_summary")
public class InternSummary {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long applyId;
    private Long studentId;
    private String content;
    private String fileUrl;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;
}
