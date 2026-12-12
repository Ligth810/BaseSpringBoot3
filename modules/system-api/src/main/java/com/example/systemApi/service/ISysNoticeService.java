package com.example.systemApi.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.systemApi.bo.notice.GetNoticeListBo;
import com.example.systemApi.bo.notice.SysNoticeBo;
import com.example.systemApi.vo.notice.SysNoticeVo;
import java.util.List;

/**
 * 公告 服务层
 */
public interface ISysNoticeService {

    /**
     * 分页查询通知公告列表
     *
     * @param bo    查询条件
     * @return 通知公告分页列表
     */
    Page<SysNoticeVo> selectPageNoticeList(GetNoticeListBo bo);

    /**
     * 查询公告信息
     *
     * @param noticeId 公告ID
     * @return 公告信息
     */
    SysNoticeVo selectNoticeById(Long noticeId);

    /**
     * 新增公告
     *
     * @param bo 公告信息
     * @return 结果
     */
    int insertNotice(SysNoticeBo bo);

    /**
     * 修改公告
     *
     * @param bo 公告信息
     * @return 结果
     */
    int updateNotice(SysNoticeBo bo);

    /**
     * 删除公告信息
     *
     * @param noticeId 公告ID
     * @return 结果
     */
    int deleteNoticeById(Long noticeId);

    /**
     * 批量删除公告信息
     *
     * @param noticeIds 需要删除的公告ID
     * @return 结果
     */
    int deleteNoticeByIds(List<Long> noticeIds);
}
