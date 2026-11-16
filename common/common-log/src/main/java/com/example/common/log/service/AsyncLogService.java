package com.example.common.log.service;

import com.example.api.domain.bo.EventLogBo;
import com.example.api.service.EventLogForUtilService;
import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AsyncLogService {

    @Resource
    private EventLogForUtilService eventLogForUtilService;

    @Async
    public void saveLog(EventLogBo dto) {
        eventLogForUtilService.insertEventLog(dto);
    }
}
