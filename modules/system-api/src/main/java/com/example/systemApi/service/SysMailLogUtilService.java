package com.example.systemApi.service;

import com.example.systemApi.bo.mail.MailSendBo;
import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class SysMailLogUtilService {

    @Resource
    private SysMailLogService sysMailLogService;

    @Async
    public void saveLog(MailSendBo bo, String subject, String content, int status, String errorMsg, String messageId) {
        sysMailLogService.saveLog(bo, subject, content, status, errorMsg, messageId);
    }
}
