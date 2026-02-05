package com.xmy.studentwork.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "登录响应信息")
public class LoginVO {
    @Schema(description = "Token令牌")
    private String token;

    @Schema(description = "角色ID (1:Admin, 2:Student, 3:Teacher)")
    private Long roleId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "真实姓名")
    private String realName;
}
