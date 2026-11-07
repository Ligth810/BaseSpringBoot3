package com.example.systemLog.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.satoken.domain.LoginUserDO;
import com.example.common.satoken.utils.LoginHelper;
import com.example.systemLog.mapper.EventLogMapper;
import com.example.systemLog.pojo.dto.eventLog.GetEventLogPageListDto;
import com.example.systemLog.pojo.vo.eventLog.GetEventLogPageListVo;
import com.example.systemLog.service.EventLogService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EventLogServiceImpl implements EventLogService {

    @Resource
    private EventLogMapper eventLogMapper;

    @Override
    public IPage<GetEventLogPageListVo> getEventLogPageList(GetEventLogPageListDto dto) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        String username = loginUser.getUsername();
        Long userTypeDm = loginUser.getUserTypeDm();
        IPage<GetEventLogPageListVo> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        return eventLogMapper.getEventLogPageList(page, dto, username, userTypeDm);
    }
}
