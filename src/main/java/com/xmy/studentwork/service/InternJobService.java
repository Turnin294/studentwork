package com.xmy.studentwork.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.entity.InternJob;
import com.xmy.studentwork.entity.dto.InternJobDTO;

public interface InternJobService {

    /**
     * 发布岗位 (教师/企业)
     */
    void publishJob(Long userId, InternJobDTO dto);

    /**
     * 修改岗位
     */
    void updateJob(InternJobDTO dto);

    /**
     * 删除岗位
     */
    void deleteJob(Long id);

    /**
     * 管理端列表
     */
    Page<InternJob> getAdminJobList(Integer page, Integer size, String name, Long userId);

    /**
     * 更新状态
     */
    /**
     * 更新状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 审核岗位
     */
    void auditJob(com.xmy.studentwork.entity.dto.AuditDTO dto);

    /**
     * 分页查询岗位 (教师/学生通用)
     */
    Page<InternJob> getJobPage(Integer page, Integer size, String keyword, Integer status);

    /**
     * 获取详情
     */
    InternJob getJobDetail(Long id);
}
