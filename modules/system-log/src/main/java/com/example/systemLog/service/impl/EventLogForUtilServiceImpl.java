package com.example.systemLog.service.impl;

import com.example.common.core.utils.MapstructUtils;
import com.example.api.log.domain.dto.EventLogDto;
import com.example.api.log.service.EventLogForUtilService;
import com.example.systemLog.mapper.EventLogMapper;
import com.example.api.log.domain.Do.EventLogDo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EventLogForUtilServiceImpl implements EventLogForUtilService {

    @Resource
    private EventLogMapper eventLogMapper;

    @Override
    public void insertEventLog(EventLogDto dto) {
        EventLogDo eventLogDo = MapstructUtils.convert(dto, EventLogDo.class);
        eventLogMapper.insert(eventLogDo);
    }
}
