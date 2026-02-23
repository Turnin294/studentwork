package com.xmy.studentwork.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class User implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    /**
     * 密码 (仅用于接收和存储，返回前端时应通过 VO 过滤)
     */
    private String password;

    private String realName;

    private String mobile;

    private Long roleId;

    /**
     * 状态 1:正常 0:禁用
     */
    private Integer status;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 简历附件URL
     */
    private String resumeUrl;
}
