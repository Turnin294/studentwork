package com.xmy.studentwork.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "用户管理参数")
public class UserDTO {

    @Schema(description = "用户名/学号")
    @NotBlank(message = "用户名不能为空")
    private String username;

    @Schema(description = "真实姓名")
    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    @Schema(description = "手机号")
    @jakarta.validation.constraints.Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String mobile;

    @Schema(description = "角色ID (1:Admin, 2:Teacher, 3:Student)")
    @NotNull(message = "角色不能为空")
    private Long roleId;

    @Schema(description = "密码 (仅新增时必填，修改时若为空则不改)")
    private String password;

    @Schema(description = "学院名称")
    private String collegeName;

    @Schema(description = "专业名称")
    private String majorName;

    @Schema(description = "班级名称")
    private String className;

    // --- 企业专属字段 ---

    @Schema(description = "统一社会信用代码")
    private String companyCode;

    @Schema(description = "企业联系人")
    private String contactPerson;

    @Schema(description = "企业地址")
    private String companyAddress;

    @Schema(description = "企业简介")
    private String companyDesc;

    @Schema(description = "营业执照URL")
    private String licenseUrl;
}
