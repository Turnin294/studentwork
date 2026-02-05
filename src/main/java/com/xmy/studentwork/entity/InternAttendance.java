package com.xmy.studentwork.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("intern_attendance")
public class InternAttendance {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;

    private Long internApplyId;

    private LocalDate attendanceDate;

    private LocalTime attendanceTime;

    private String address;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private Integer status;

    private LocalDateTime createTime;
}
