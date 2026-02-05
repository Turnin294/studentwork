package com.xmy.studentwork.entity.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.util.Date;

@Data
@ColumnWidth(20)
public class InternApplyExportVO {

    @ExcelProperty("申请ID")
    @ColumnWidth(10)
    private Long id;

    @ExcelProperty("学号")
    private String studentNo;

    @ExcelProperty("真实姓名")
    private String studentName;

    @ExcelProperty("实习单位")
    @ColumnWidth(25)
    private String companyName;

    @ExcelProperty("岗位名称")
    private String positionName;

    @ExcelProperty("申请状态")
    private String statusStr; // 转换后的状态文本

    @ExcelProperty("实习成绩")
    @ColumnWidth(10)
    private Integer score;

    @ExcelProperty("申请时间")
    @ColumnWidth(20)
    private Date createTime;
}
