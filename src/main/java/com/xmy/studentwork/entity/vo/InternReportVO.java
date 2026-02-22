package com.xmy.studentwork.entity.vo;

import com.xmy.studentwork.entity.InternReport;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "实习周报视图对象")
public class InternReportVO extends InternReport {

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "实习单位")
    private String companyName;

    @Schema(description = "实习岗位")
    private String positionName;
}
