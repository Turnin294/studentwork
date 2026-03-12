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

    // --- 企业专属字段 ---

    /**
     * 统一社会信用代码
     */
    private String companyCode;

    /**
     * 企业联系人
     */
    private String contactPerson;

    /**
     * 企业地址
     */
    private String companyAddress;

    /**
     * 企业经度
     */
    private java.math.BigDecimal companyLongitude;

    /**
     * 企业纬度
     */
    private java.math.BigDecimal companyLatitude;

    /**
     * 企业简介
     */
    private String companyDesc;

    /**
     * 营业执照URL
     */
    private String licenseUrl;

    // --- 组织架构补充字段（虚拟） ---

    /**
     * 学院名称
     */
    private String collegeName;

    /**
     * 专业名称
     */
    private String majorName;

    /**
     * 班级名称
     */
    private String className;
}
