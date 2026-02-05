package com.xmy.studentwork.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("intern_apply")
public class InternApply {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;
    private Long jobId;

    private String companyName;
    private String positionName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    private String contactPerson;
    private String contactPhone;

    private String applyReason;

    /**
     * 实习成绩 (教师)
     */
    private Integer score;
    private String teacherComment;

    /**
     * 实习成绩 (企业)
     */
    private Integer companyScore;
    private String companyComment;

    /**
     * 状态 0:申请中 1:导师通过 2:驳回 3:实习中 4:已结束
     */
    private Integer status;

    private LocalDateTime createTime;
}
