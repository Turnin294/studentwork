package com.xmy.studentwork.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "实习评分参数")
public class EvaluateDTO {

    @Schema(description = "申请ID")
    @NotNull(message = "ID不能为空")
    private Long id;

    @Schema(description = "分数 (0-100)")
    @NotNull(message = "分数不能为空")
    @Min(0)
    @Max(100)
    private Integer score;

    @Schema(description = "实习总结分数 (0-100)")
    @Min(0)
    @Max(100)
    private Integer summaryScore;

    @Schema(description = "评语")
    private String teacherComment;
}
