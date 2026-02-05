package com.xmy.studentwork.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.entity.SysNotice;
import com.xmy.studentwork.entity.dto.NoticeDTO;
import com.xmy.studentwork.mapper.SysNoticeMapper;
import com.xmy.studentwork.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NoticeServiceImpl implements NoticeService {
    private final SysNoticeMapper noticeMapper;

    @Override
    public void addNotice(Long publisherId, NoticeDTO dto) {
        SysNotice notice = new SysNotice();
        notice.setTitle(dto.getTitle());
        notice.setContent(dto.getContent());
        notice.setPublisherId(publisherId);
        noticeMapper.insert(notice);
    }

    @Override
    public void removeNotice(Long id) {
        noticeMapper.deleteById(id);
    }

    @Override
    public Page<SysNotice> getNoticePage(Integer page, Integer size, String keyword) {
        return noticeMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<SysNotice>()
                .like(StrUtil.isNotBlank(keyword), SysNotice::getTitle, keyword)
                .orderByDesc(SysNotice::getCreateTime));
    }
}
