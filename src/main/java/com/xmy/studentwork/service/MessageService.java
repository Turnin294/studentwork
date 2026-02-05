package com.xmy.studentwork.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.entity.SysMessage;

import java.util.List;

public interface MessageService {
    /**
     * 发送系统消息
     * 
     * @param receiverId 接收人ID
     * @param title      标题
     * @param content    内容
     */
    void send(Long receiverId, String title, String content);

    /**
     * 获取我的消息 (分页)
     */
    Page<SysMessage> getMyMessages(Long userId, Integer page, Integer size);

    /**
     * 标记已读
     */
    void read(Long userId, Long id);

    /**
     * 获取未读数量
     */
    Long getUnreadCount(Long userId);
}
