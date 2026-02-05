package com.xmy.studentwork.entity.vo;

import com.xmy.studentwork.entity.InternLeave;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class InternLeaveVO extends InternLeave {
    private String studentName;
}
