package com.xmy.studentwork.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xmy.studentwork.entity.SysNotice;
import com.xmy.studentwork.entity.dto.NoticeDTO;

public interface NoticeService {
    void addNotice(Long publisherId, NoticeDTO dto);

    void removeNotice(Long id);

    Page<SysNotice> getNoticePage(Integer page, Integer size, String keyword);
}
