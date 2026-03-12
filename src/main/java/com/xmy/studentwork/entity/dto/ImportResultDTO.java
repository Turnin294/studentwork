package com.xmy.studentwork.entity.dto;

import lombok.Data;

import java.util.List;

/**
 * 批量导入结果
 */
@Data
public class ImportResultDTO {

    /**
     * 成功导入数量
     */
    private Integer successCount;

    /**
     * 失败数量
     */
    private Integer failCount;

    /**
     * 失败详情
     */
    private List<String> failMessages;

    public ImportResultDTO() {
        this.successCount = 0;
        this.failCount = 0;
        this.failMessages = new java.util.ArrayList<>();
    }

    public void addSuccess() {
        this.successCount++;
    }

    public void addFail(String message) {
        this.failCount++;
        this.failMessages.add(message);
    }
}
