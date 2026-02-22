package com.xmy.studentwork.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "实习总结提交参数")
public class InternSummaryDTO {

    @Schema(description = "申请ID")
    @NotNull(message = "实习申请ID不能为空")
    private Long applyId;

    @Schema(description = "总结内容")
    @NotBlank(message = "总结内容不能为空")
    private String content;

    @Schema(description = "附件URL")
    private String fileUrl;
}
