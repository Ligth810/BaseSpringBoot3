package com.example.log.service;

import com.example.log.pojo.dto.eventLog.EventLogDto;
import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AsyncLogService {

    @Resource
    private EventLogService eventLogService;

    @Async
    public void saveLog(EventLogDto dto) {
        eventLogService.insertEventLog(dto);
    }
}
