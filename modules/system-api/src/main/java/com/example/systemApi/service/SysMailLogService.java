package com.example.systemApi.service;

import com.example.systemApi.bo.mail.MailSendBo;

/**
 * 邮件发送记录表(SysMailLog)表服务接口
 *
 * @author 黄家力
 * @since 2026-12-09 23:11:47
 */
public interface SysMailLogService {

    /**
     * @description 插入发送记录
     * @author 黄家力
     * @date 2026/12/9 23:17
     * @param bo 发送参数
     */
    void saveLog(MailSendBo bo, String subject, String content, int status, String errorMsg, String messageId);
}
