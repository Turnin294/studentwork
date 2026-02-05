package com.xmy.studentwork.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "发布/修改实习岗位")
public class InternJobDTO {

    @Schema(description = "岗位ID (仅修改时需要)")
    private Long id;

    @Schema(description = "公司名称")
    @NotBlank(message = "公司名称不能为空")
    private String companyName;

    @Schema(description = "岗位名称")
    @NotBlank(message = "岗位名称不能为空")
    private String jobName;

    @Schema(description = "岗位简介/要求")
    private String intro;

    @Schema(description = "招聘名额")
    @NotNull(message = "名额不能为空")
    @Min(1)
    private Integer totalCount;

    @Schema(description = "截止日期")
    @NotNull(message = "截止日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate deadline;

    @Schema(description = "状态 1:招聘中 0:停止 (仅修改时有效)")
    private Integer status;
}
