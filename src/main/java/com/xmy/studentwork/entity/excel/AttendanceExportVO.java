package com.xmy.studentwork.entity.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AttendanceExportVO implements Serializable {
    @ExcelProperty("学生姓名")
    private String studentName;

    @ExcelProperty("实习单位")
    private String companyName;

    @ExcelProperty("打卡日期")
    private LocalDate attendanceDate;

    @ExcelProperty("打卡时间")
    private LocalTime attendanceTime;

    @ExcelProperty("打卡地点")
    private String address;

    @ExcelProperty("打卡状态")
    private String statusStr; // 正常/迟到/早退
}
