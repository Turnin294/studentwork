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
     * 实习总结成绩
     */
    private Integer summaryScore;

    /**
     * 综合成绩 (计算得出)
     */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private Double totalScore;

    public Double getTotalScore() {
        if (score == null && companyScore == null && summaryScore == null) {
            return null;
        }
        double s = (score == null ? 0 : score) * 0.3
                + (companyScore == null ? 0 : companyScore) * 0.4
                + (summaryScore == null ? 0 : summaryScore) * 0.3;
        return Math.round(s * 100.0) / 100.0;
    }

    /**
     * 状态 0:申请中 1:导师通过 2:驳回 3:实习中 4:已结束
     */
    private Integer status;

    private LocalDateTime createTime;
}
