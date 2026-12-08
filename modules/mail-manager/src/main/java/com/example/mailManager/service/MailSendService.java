package com.example.mailManager.service;

import com.example.mailManager.bo.MailSendBo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 邮件发送服务
 */
public interface MailSendService {

    /**
     * 发送邮件（可选发件账号、场景、模板、附件），并记录发送日志
     *
     * @param bo    发送参数（accountId 不传时使用默认账号；templateCode 不传时使用主题/正文直发）
     * @param files 附件列表（可空）
     * @return 邮件 messageId
     */
    String send(MailSendBo bo, MultipartFile[] files);
}
