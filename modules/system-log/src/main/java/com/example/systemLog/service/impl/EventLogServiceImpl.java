package com.example.systemLog.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.satoken.domain.LoginUserDO;
import com.example.common.satoken.utils.LoginHelper;
import com.example.systemLog.mapper.EventLogMapper;
import com.example.systemLog.bo.eventLog.GetEventLogPageListBo;
import com.example.systemLog.vo.eventLog.GetEventLogPageListVo;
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
    public Page<GetEventLogPageListVo> getEventLogPage(GetEventLogPageListBo bo) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        String username = loginUser.getUsername();
        Long userTypeDm = loginUser.getUserTypeDm();
        return eventLogMapper.getEventLogPage(bo.build(), bo, username, userTypeDm);
    }
}
