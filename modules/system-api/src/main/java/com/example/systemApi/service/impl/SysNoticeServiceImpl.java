package com.example.systemApi.service.impl;

import com.example.common.core.utils.MapstructUtils;
import com.example.common.satoken.utils.LoginHelper;
import com.example.systemApi.bo.notice.SysNoticeBo;
import com.example.systemApi.entity.SysNoticeEntity;
import com.example.systemApi.mapper.SysNoticeMapper;
import com.example.systemApi.service.ISysNoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SysNoticeServiceImpl implements ISysNoticeService {

    private final SysNoticeMapper noticeMapper;

    @Override
    public int insertNotice(SysNoticeBo bo) {
        SysNoticeEntity notice = MapstructUtils.convert(bo, SysNoticeEntity.class);
        notice.setCreateBy(LoginHelper.getUserId());
        notice.setCreateTime(LocalDateTime.now());
        int rows = noticeMapper.insert(notice);
        bo.setNoticeId(notice.getNoticeId());
        return rows;
    }

    @Override
    public int updateNotice(SysNoticeBo bo) {
        SysNoticeEntity notice = MapstructUtils.convert(bo, SysNoticeEntity.class);
        notice.setUpdateBy(LoginHelper.getUserId());
        notice.setUpdateTime(LocalDateTime.now());
        int rows = noticeMapper.updateById(notice);
        return rows;
    }
}
