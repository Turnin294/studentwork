package com.xmy.studentwork.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 成绩权重配置DTO
 */
@Data
@Schema(description = "成绩权重配置")
public class ScoreWeightDTO {

    @Schema(description = "教师评分权重")
    @NotNull(message = "教师权重不能为空")
    @DecimalMin(value = "0.0", message = "权重不能小于0")
    @DecimalMax(value = "1.0", message = "权重不能大于1")
    private Double teacherWeight;

    @Schema(description = "企业评分权重")
    @NotNull(message = "企业权重不能为空")
    @DecimalMin(value = "0.0", message = "权重不能小于0")
    @DecimalMax(value = "1.0", message = "权重不能大于1")
    private Double companyWeight;

    @Schema(description = "实习总结评分权重")
    @NotNull(message = "总结权重不能为空")
    @DecimalMin(value = "0.0", message = "权重不能小于0")
    @DecimalMax(value = "1.0", message = "权重不能大于1")
    private Double summaryWeight;
}
