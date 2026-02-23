package com.xmy.studentwork.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Schema(description = "修改个人信息入参")
public class UpdateProfileDTO {

    @Schema(description = "真实姓名")
    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    @Schema(description = "手机号")
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String mobile;

    @Schema(description = "简历URL")
    private String resumeUrl;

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
