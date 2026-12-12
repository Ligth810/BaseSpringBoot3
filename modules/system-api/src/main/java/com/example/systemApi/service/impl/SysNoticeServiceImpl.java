package com.example.systemApi.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.utils.MapstructUtils;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.common.satoken.utils.LoginHelper;
import com.example.systemApi.bo.notice.GetNoticeListBo;
import com.example.systemApi.bo.notice.SysNoticeBo;
import com.example.systemApi.entity.SysNoticeEntity;
import com.example.systemApi.mapper.SysNoticeMapper;
import com.example.systemApi.service.ISysNoticeService;
import com.example.systemApi.vo.notice.SysNoticeVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SysNoticeServiceImpl implements ISysNoticeService {

    private final SysNoticeMapper noticeMapper;

    @Override
    public Page<SysNoticeVo> selectPageNoticeList(GetNoticeListBo bo) {
        return noticeMapper.getNoticeList(bo.build(), bo);
    }

    @Override
    public SysNoticeVo selectNoticeById(Long noticeId) {
        return noticeMapper.selectVoById(noticeId, SysNoticeVo.class);
    }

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

    @Override
    public int deleteNoticeById(Long noticeId) {
        return noticeMapper.deleteById(noticeId);
    }

    @Override
    public int deleteNoticeByIds(List<Long> noticeIds) {
        return noticeMapper.deleteByIds(noticeIds);
    }
}
