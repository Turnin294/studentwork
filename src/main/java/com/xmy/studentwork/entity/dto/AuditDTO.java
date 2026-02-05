package com.xmy.studentwork.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "审批参数")
public class AuditDTO {

    @Schema(description = "申请ID")
    @NotNull(message = "ID不能为空")
    private Long id;

    @Schema(description = "审核状态 1:通过 2:驳回")
    @NotNull(message = "状态不能为空")
    private Integer status;
}
