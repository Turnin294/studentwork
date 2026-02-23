package com.xmy.studentwork.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "管理端仪表盘统计数据")
public class AdminDashboardVO {
    @Schema(description = "全校总用户数（学生）")
    private Long totalStudentCount;

    @Schema(description = "当前实习中人数")
    private Long interningCount;

    @Schema(description = "合作企业数（企业角色账号数）")
    private Long companyCount;

    @Schema(description = "累计周报数")
    private Long totalReportCount;
}
