package com.xmy.studentwork.service;

import com.xmy.studentwork.entity.InternSummary;
import com.xmy.studentwork.entity.dto.InternSummaryDTO;

public interface InternSummaryService {

    /**
     * 学生提交实习总结
     */
    void submitSummary(Long userId, InternSummaryDTO dto);

    /**
     * 学生或导师获取特定实习申请的总结
     */
    InternSummary getSummaryByApplyId(Long applyId);
}
