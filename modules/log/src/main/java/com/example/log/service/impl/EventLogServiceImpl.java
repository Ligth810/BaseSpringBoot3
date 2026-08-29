package com.example.log.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.utils.MapstructUtils;
import com.example.common.saToken.domain.LoginUserDO;
import com.example.common.saToken.utils.LoginHelper;
import com.example.log.mapper.EventLogMapper;
import com.example.log.pojo.Do.EventLogDo;
import com.example.log.pojo.dto.eventLog.EventLogDto;
import com.example.log.pojo.dto.eventLog.GetEventLogPageListDto;
import com.example.log.pojo.vo.eventLog.GetEventLogPageListVo;
import com.example.log.service.EventLogService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EventLogServiceImpl implements EventLogService {

    @Resource
    private EventLogMapper eventLogMapper;

    @Override
    public void insertEventLog(EventLogDto dto) {
        EventLogDo eventLogDo = MapstructUtils.convert(dto, EventLogDo.class);
        eventLogMapper.insert(eventLogDo);
    }

    @Override
    public IPage<GetEventLogPageListVo> getEventLogPageList(GetEventLogPageListDto dto) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        String username = loginUser.getUsername();
        Long userTypeDm = loginUser.getUserTypeDm();
        IPage<GetEventLogPageListVo> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        return eventLogMapper.getEventLogPageList(page, dto, username, userTypeDm);
    }
}
