package com.example.api.service;

import com.example.api.domain.bo.EventLogBo;

public interface EventLogForUtilService {

    /**
     * @description 新增操作日志
     * @author 黄家力
     * @date 2026/8/29 02:18
     * @param dto 操作日志对象
     */
    void insertEventLog(EventLogBo dto);
}
