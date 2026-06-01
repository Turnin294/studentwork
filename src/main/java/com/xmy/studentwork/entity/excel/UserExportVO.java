package com.xmy.studentwork.entity.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class UserExportVO implements Serializable {

    @ExcelProperty("用户ID")
    private Long id;

    @ExcelProperty("用户名/学号")
    private String username;

    @ExcelProperty("真实姓名")
    private String realName;

    @ExcelProperty("手机号")
    private String mobile;

    @ExcelProperty("角色")
    private String roleName;

    @ExcelProperty("状态")
    private String statusName;

    @ExcelProperty("学院")
    private String collegeName;

    @ExcelProperty("专业")
    private String majorName;

    @ExcelProperty("班级")
    private String className;

    @ExcelProperty("企业联系人")
    private String contactPerson;

    @ExcelProperty("企业地址")
    private String companyAddress;

    @ExcelProperty("创建时间")
    private LocalDateTime createTime;
}
