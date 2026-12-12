package com.example.systemApi.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.systemApi.bo.notice.GetNoticeListBo;
import com.example.systemApi.bo.notice.SysNoticeBo;
import com.example.systemApi.vo.notice.SysNoticeVo;
import org.apache.ibatis.annotations.Mapper;
import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import com.example.systemApi.entity.SysNoticeEntity;

@Mapper
public interface SysNoticeMapper extends BaseMapperPlus<SysNoticeMapper, SysNoticeEntity> {

    /**
     * @description 分页查询通知公告列表
     * @author 黄家力
     * @date 2026/12/12 23:52
     * @param bo
     * @return 分页列表
     */
    Page<SysNoticeVo> getNoticeList(Page<SysNoticeVo> page, GetNoticeListBo bo);

    /**
     * @description 获取通知公告详情
     * @author 黄家力
     * @date 2026/12/12 23:52
     * @param id
     * @return SysNoticeVo
     */
    SysNoticeVo getNoticeById(Long id);
}
