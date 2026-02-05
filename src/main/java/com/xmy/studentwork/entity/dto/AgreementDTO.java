package com.xmy.studentwork.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "三方协议操作")
public class AgreementDTO {

    @Schema(description = "协议ID (审核/确认时必填)")
    private Long id;

    @Schema(description = "协议文件URL (学生提交时必填)")
    private String fileUrl;

    @Schema(description = "状态 (审核时必填)")
    private Integer status;

    @Schema(description = "备注/驳回理由")
    private String remark;
}
