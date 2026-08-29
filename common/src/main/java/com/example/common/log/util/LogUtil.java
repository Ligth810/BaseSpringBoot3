package com.example.common.log.util;

import com.example.api.log.domain.dto.EventLogDto;import com.example.common.core.utils.SpringUtils;
import com.example.common.log.enums.LogRateEnum;
import com.example.common.log.enums.LogTypeEnum;
import com.example.common.saToken.domain.LoginUserDO;
import com.example.common.log.service.AsyncLogService;
import java.util.Date;

public class LogUtil {

    public static void eventLog(LoginUserDO user, String type, String event, String level) {
        AsyncLogService asyncLogService = SpringUtils.getBean(AsyncLogService.class);
        EventLogDto log = new EventLogDto();
        log.setUserId(user.getId());
        log.setUsername(user.getUsername());
        if (type == null) {
            log.setType(LogTypeEnum.SYSTEM.getType());
        } else {
            log.setType(type);
        }
        log.setUserTypeDm(user.getUserTypeDm());
        log.setUserTypeName(user.getUserTypeName());
        log.setTime(new Date());
        log.setEvent(event);
        if (level == null) {
            log.setRate(LogRateEnum.INFO.getRate());
        } else {
            log.setRate(level);
        }
        asyncLogService.saveLog(log);
    }
}
