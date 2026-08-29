package com.example.api.log.service;

import com.example.api.log.domain.dto.EventLogDto;

public interface EventLogForUtilService {

    /**
     * @description 新增操作日志
     * @author 黄家力
     * @date 2026/8/29 02:18
     * @param dto 操作日志对象
     */
    void insertEventLog(EventLogDto dto);
}
