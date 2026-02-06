package com.xmy.studentwork.entity.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ReportExportVO implements Serializable {
    @ExcelProperty("学生姓名")
    private String studentName;

    @ExcelProperty("实习单位")
    private String companyName;

    @ExcelProperty("学生学号")
    private String studentNo;

    @ExcelProperty("周报标题")
    private String title;

    @ExcelProperty("开始日期")
    private LocalDate startDate;

    @ExcelProperty("结束日期")
    private LocalDate endDate;

    @ExcelProperty("周报内容")
    private String content;

    @ExcelProperty("提交时间")
    private LocalDateTime createTime;
}
