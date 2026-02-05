package com.xmy.studentwork.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "教师端仪表盘数据")
public class TeacherDashboardVO {
    @Schema(description = "待审批申请数")
    private Long pendingApplyCount;

    @Schema(description = "正在实习学生数")
    private Long interningCount;

    @Schema(description = "招聘中岗位数")
    private Long activeJobCount;

    @Schema(description = "累计申请总数")
    private Long totalApplyCount;
}
