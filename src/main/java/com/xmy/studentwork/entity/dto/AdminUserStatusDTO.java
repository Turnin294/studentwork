package com.xmy.studentwork.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "用户状态更新参数")
public class AdminUserStatusDTO {

    @Schema(description = "用户ID")
    @NotNull(message = "ID不能为空")
    private Long id;

    @Schema(description = "状态 1:正常 0:禁用")
    @NotNull(message = "状态不能为空")
    private Integer status;
}
