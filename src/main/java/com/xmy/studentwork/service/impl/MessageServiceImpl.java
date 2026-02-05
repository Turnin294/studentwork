package com.xmy.studentwork.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.entity.SysMessage;
import com.xmy.studentwork.mapper.SysMessageMapper;
import com.xmy.studentwork.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {
    private final SysMessageMapper messageMapper;

    @Override
    public void send(Long receiverId, String title, String content) {
        SysMessage msg = new SysMessage();
        msg.setReceiverId(receiverId);
        msg.setTitle(title);
        msg.setContent(content);
        msg.setIsRead(0);
        messageMapper.insert(msg);
    }

    @Override
    public Page<SysMessage> getMyMessages(Long userId, Integer page, Integer size) {
        Page<SysMessage> pageInfo = new Page<>(page, size);
        return messageMapper.selectPage(pageInfo, new LambdaQueryWrapper<SysMessage>()
                .eq(SysMessage::getReceiverId, userId)
                .orderByDesc(SysMessage::getCreateTime));
    }

    @Override
    public void read(Long userId, Long id) {
        SysMessage msg = messageMapper.selectById(id);
        if (msg != null && msg.getReceiverId().equals(userId)) {
            msg.setIsRead(1);
            messageMapper.updateById(msg);
        }
    }

    @Override
    public Long getUnreadCount(Long userId) {
        return messageMapper.selectCount(new LambdaQueryWrapper<SysMessage>()
                .eq(SysMessage::getReceiverId, userId)
                .eq(SysMessage::getIsRead, 0));
    }
}
