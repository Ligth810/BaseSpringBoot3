package com.example.systemLog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.systemLog.bo.eventLog.GetEventLogPageListBo;
import com.example.systemLog.vo.eventLog.GetEventLogPageListVo;

public interface EventLogService {

    /**
     * @description 获取日志数据
     * @author 黄家力
     * @date 2026/1/2 下午10:45
     * @return Page<GetEventLogPageListVo>
     */
    Page<GetEventLogPageListVo> getEventLogPage(GetEventLogPageListBo bo);
}
