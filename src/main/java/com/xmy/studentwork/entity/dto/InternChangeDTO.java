package com.xmy.studentwork.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "实习变更申请DTO")
public class InternChangeDTO {

    @Schema(description = "新单位名称")
    @NotBlank(message = "新单位名称不能为空")
    private String newCompany;

    @Schema(description = "新岗位名称")
    @NotBlank(message = "新岗位名称不能为空")
    private String newPosition;

    @Schema(description = "新联系人")
    private String newContact;

    @Schema(description = "新联系电话")
    private String newPhone;

    @Schema(description = "变更原因")
    @NotBlank(message = "变更原因不能为空")
    private String reason;
}
