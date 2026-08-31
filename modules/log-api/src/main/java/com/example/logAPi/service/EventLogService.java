package com.example.logAPi.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.logAPi.pojo.dto.eventLog.GetEventLogPageListDto;
import com.example.logAPi.pojo.vo.eventLog.GetEventLogPageListVo;

public interface EventLogService {

    /**
     * @description 获取日志数据
     * @author 黄家力
     * @date 2026/1/2 下午10:45
     * @return IPage<GetEventLogPageListVo>
     */
    IPage<GetEventLogPageListVo> getEventLogPageList(GetEventLogPageListDto dto);
}
