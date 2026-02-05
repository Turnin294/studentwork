package com.xmy.studentwork.entity.vo;

import com.xmy.studentwork.entity.InternApply;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "实习申请视图对象")
public class InternApplyVO extends InternApply {

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "学号/用户名")
    private String studentNo;
}
