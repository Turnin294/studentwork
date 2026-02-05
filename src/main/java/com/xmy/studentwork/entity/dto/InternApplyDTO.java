package com.xmy.studentwork.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "实习申请提交参数")
public class InternApplyDTO {

    @Schema(description = "实习单位", example = "字节跳动")
    @NotBlank(message = "实习单位不能为空")
    private String companyName;

    @Schema(description = "实习岗位", example = "Java后端开发")
    @NotBlank(message = "实习岗位不能为空")
    private String positionName;

    @Schema(description = "开始时间")
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    @NotNull(message = "结束时间不能为空")
    @Future(message = "结束时间必须在未来")
    private LocalDateTime endTime;

    @Schema(description = "企业联系人")
    private String contactPerson;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "申请理由")
    @NotBlank(message = "申请理由不能为空")
    private String applyReason;
}
