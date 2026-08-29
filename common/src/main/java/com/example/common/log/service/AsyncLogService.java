package com.example.common.log.service;

import com.example.api.log.domain.dto.EventLogDto;
import com.example.api.log.service.EventLogForUtilService;
import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AsyncLogService {

    @Resource
    private EventLogForUtilService eventLogForUtilService;

    @Async
    public void saveLog(EventLogDto dto) {
        eventLogForUtilService.insertEventLog(dto);
    }
}
