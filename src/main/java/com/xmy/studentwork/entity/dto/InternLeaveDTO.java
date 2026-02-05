package com.xmy.studentwork.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "请假申请DTO")
public class InternLeaveDTO {

    @Schema(description = "类型 1:病假 2:事假")
    @NotNull(message = "请假类型不能为空")
    private Integer type;

    @Schema(description = "开始时间")
    @NotNull(message = "开始时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    @NotNull(message = "结束时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @Schema(description = "请假天数")
    @NotNull(message = "请假天数不能为空")
    private Integer days;

    @Schema(description = "请假原因")
    @NotBlank(message = "请假原因不能为空")
    private String reason;
}
