package com.xmy.studentwork.entity.vo;

import com.xmy.studentwork.entity.InternAttendance;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AttendanceVO extends InternAttendance {
    private String studentName;
    private String companyName;
}
