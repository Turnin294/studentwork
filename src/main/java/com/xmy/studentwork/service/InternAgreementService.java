package com.xmy.studentwork.service;

import com.xmy.studentwork.entity.InternAgreement;
import com.xmy.studentwork.entity.dto.AgreementDTO;

import java.util.List;

public interface InternAgreementService {

    /**
     * 学生提交三方协议
     */
    void submit(Long userId, String fileUrl);

    /**
     * 企业确认三方协议
     */
    void confirm(Long userId, Long id);

    /**
     * 教师审核三方协议
     */
    void audit(Long id, Integer status, String remark);

    /**
     * 获取列表 (根据角色自动过滤)
     */
    List<InternAgreement> list(Long userId, String role);
}
