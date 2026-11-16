package com.example.systemLog.service.impl;

import com.example.api.domain.bo.EventLogBo;
import com.example.common.core.utils.MapstructUtils;
import com.example.api.service.EventLogForUtilService;
import com.example.systemLog.mapper.EventLogMapper;
import com.example.api.domain.entity.EventLogEntity;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EventLogForUtilServiceImpl implements EventLogForUtilService {

    @Resource
    private EventLogMapper eventLogMapper;

    @Override
    public void insertEventLog(EventLogBo dto) {
        EventLogEntity eventLogEntity = MapstructUtils.convert(dto, EventLogEntity.class);
        eventLogMapper.insert(eventLogEntity);
    }
}
