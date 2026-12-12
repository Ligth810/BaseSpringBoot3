package com.example.systemApi.service;

import com.example.systemApi.bo.notice.SysNoticeBo;

/**
 * 公告 服务层
 */
public interface ISysNoticeService {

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
}
