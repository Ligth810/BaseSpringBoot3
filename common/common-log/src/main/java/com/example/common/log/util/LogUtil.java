package com.example.common.log.util;

import com.example.api.domain.bo.EventLogBo;
import com.example.common.core.utils.DateUtils;
import com.example.common.core.utils.SpringUtils;
import com.example.common.log.enums.LogRateEnum;
import com.example.common.log.enums.LogTypeEnum;
import com.example.common.satoken.domain.LoginUserDO;
import com.example.common.log.service.AsyncLogService;

public class LogUtil {

    public static void eventLog(LoginUserDO user, String type, String event, String level) {
        AsyncLogService asyncLogService = SpringUtils.getBean(AsyncLogService.class);
        if (user == null) {
            EventLogBo log = new EventLogBo();
            log.setUserId(0L);
            log.setUsername("用户注册");
            if (type == null) {
                log.setType(LogTypeEnum.SYSTEM.getType());
            } else {
                log.setType(type);
            }
            log.setUserTypeDm(1L);
            log.setUserTypeName("普通用户");
            log.setTime(DateUtils.getTime());
            log.setEvent(event);
            if (level == null) {
                log.setRate(LogRateEnum.INFO.getRate());
            } else {
                log.setRate(level);
            }
            asyncLogService.saveLog(log);
        }
        EventLogBo log = new EventLogBo();
        log.setUserId(user.getId());
        log.setUsername(user.getUsername());
        if (type == null) {
            log.setType(LogTypeEnum.SYSTEM.getType());
        } else {
            log.setType(type);
        }
        log.setUserTypeDm(user.getUserTypeDm());
        log.setUserTypeName(user.getUserTypeName());
        log.setTime(DateUtils.getTime());
        log.setEvent(event);
        if (level == null) {
            log.setRate(LogRateEnum.INFO.getRate());
        } else {
            log.setRate(level);
        }
        asyncLogService.saveLog(log);
    }
}
