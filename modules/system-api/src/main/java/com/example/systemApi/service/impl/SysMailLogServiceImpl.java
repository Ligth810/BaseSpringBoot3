package com.example.systemApi.service.impl;

import cn.hutool.core.util.StrUtil;
import com.example.common.mail.config.properties.MailProperties;
import com.example.systemApi.bo.mail.MailSendBo;
import com.example.systemApi.entity.SysMailLogEntity;
import com.example.systemApi.mapper.SysMailLogMapper;
import com.example.systemApi.service.SysMailLogService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 邮件发送记录表(SysMailLog)表服务实现类
 *
 * @author 黄家力
 * @since 2026-12-09 23:11:47
 */
@Service
@Transactional
public class SysMailLogServiceImpl implements SysMailLogService {

    @Resource
    private SysMailLogMapper sysMailLogMapper;

    @Resource
    private MailProperties mailProperties;

    @Override
    public void saveLog(MailSendBo bo, String subject, String content, int status, String errorMsg, String messageId) {
        SysMailLogEntity logEntity = new SysMailLogEntity();
        // 使用配置文件默认邮箱，account_name 记录发件邮箱地址
        logEntity.setAccountName(StrUtil.isNotBlank(mailProperties.getFrom()) ? mailProperties.getFrom() : mailProperties.getUsername());
        logEntity.setToAddress(bo.getTo());
        logEntity.setCcAddress(bo.getCc());
        logEntity.setBccAddress(bo.getBcc());
        logEntity.setSubject(subject);
        logEntity.setContent(content);
        logEntity.setBusinessType(bo.getBusinessType());
        logEntity.setTemplateCode(bo.getTemplateCode());
        logEntity.setStatus(status);
        logEntity.setErrorMsg(errorMsg);
        logEntity.setMessageId(messageId);
        logEntity.setSendTime(LocalDateTime.now());
        logEntity.setCreateTime(LocalDateTime.now());
        sysMailLogMapper.insert(logEntity);
    }
}
