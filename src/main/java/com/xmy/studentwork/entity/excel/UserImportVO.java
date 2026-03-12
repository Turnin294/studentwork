package com.xmy.studentwork.entity.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户批量导入Excel模板
 */
@Data
public class UserImportVO implements Serializable {

    @ExcelProperty(value = "用户名/学号", index = 0)
    private String username;

    @ExcelProperty(value = "真实姓名", index = 1)
    private String realName;

    @ExcelProperty(value = "手机号", index = 2)
    private String mobile;

    @ExcelProperty(value = "角色", index = 3)
    private String roleName; // 学生/教师/企业/管理员

    @ExcelProperty(value = "学院", index = 4)
    private String collegeName;

    @ExcelProperty(value = "专业", index = 5)
    private String majorName;

    @ExcelProperty(value = "班级", index = 6)
    private String className;

    @ExcelProperty(value = "初始密码", index = 7)
    private String password; // 可选，默认123456
}
