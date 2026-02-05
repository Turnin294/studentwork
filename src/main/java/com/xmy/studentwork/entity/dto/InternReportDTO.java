package com.xmy.studentwork.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "周报提交参数")
public class InternReportDTO {

    @Schema(description = "关联的实习申请ID")
    @NotNull(message = "实习ID不能为空")
    private Long applyId;

    @Schema(description = "标题")
    @NotBlank(message = "标题不能为空")
    private String title;

    @Schema(description = "周报内容")
    @NotBlank(message = "内容不能为空")
    private String content;

    @Schema(description = "附件URL")
    private String fileUrl;

    @Schema(description = "开始日期")
    @NotNull(message = "开始日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @Schema(description = "结束日期")
    @NotNull(message = "结束日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
}
