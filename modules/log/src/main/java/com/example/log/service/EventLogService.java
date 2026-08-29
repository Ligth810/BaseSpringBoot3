package com.example.log.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.log.pojo.dto.eventLog.EventLogDto;
import com.example.log.pojo.dto.eventLog.GetEventLogPageListDto;
import com.example.log.pojo.vo.eventLog.GetEventLogPageListVo;

public interface EventLogService {

    /**
     * @description 新增操作日志
     * @author 黄家力
     * @date 2026/8/29 02:18
     * @param dto 操作日志对象
     */
    void insertEventLog(EventLogDto dto);

    /**
     * @description 获取日志数据
     * @author 黄家力
     * @date 2026/1/2 下午10:45
     * @return IPage<GetEventLogPageListVo>
     */
    IPage<GetEventLogPageListVo> getEventLogPageList(GetEventLogPageListDto dto);
}
