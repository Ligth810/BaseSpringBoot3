package com.example.mailManager.service.impl;

import org.apache.commons.io.FileUtils;
import cn.hutool.core.util.CharUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.mail.MailAccount;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.common.core.exception.ServiceException;
import com.example.common.core.utils.StringUtils;
import com.example.common.mail.constant.EmailBusinessType;
import com.example.common.mail.utils.MailUtils;
import com.example.mailManager.bo.MailSendBo;
import com.example.mailManager.entity.MailAccountEntity;
import com.example.mailManager.entity.MailLogEntity;
import com.example.mailManager.factory.MailSenderFactory;
import com.example.mailManager.mapper.MailAccountMapper;
import com.example.mailManager.mapper.MailLogMapper;
import com.example.mailManager.service.MailSendService;
import com.example.mailManager.service.MailTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class MailSendServiceImpl implements MailSendService {

    @Autowired
    private MailSenderFactory mailSenderFactory;

    @Autowired
    private MailAccountMapper mailAccountMapper;

    @Autowired
    private MailTemplateService mailTemplateService;

    @Autowired
    private MailLogMapper mailLogMapper;

    @Override
    public String send(MailSendBo bo, MultipartFile[] files) {
        // 解析发件账号（未指定时走默认账号，无默认账号回退 spring.mail 配置）
        MailAccountEntity accountEntity = resolveAccountEntity(bo.getAccountId());
        MailAccount account = mailSenderFactory.getMailAccount(bo.getAccountId());

        // 主题与正文：优先按模板渲染
        String subject;
        String content;
        if (StringUtils.isNotBlank(bo.getTemplateCode())) {
            String[] rendered = mailTemplateService.renderByCode(bo.getTemplateCode(), bo.getParams());
            subject = rendered[0];
            content = rendered[1];
        } else {
            if (StringUtils.isBlank(bo.getSubject()) || StringUtils.isBlank(bo.getContent())) {
                throw new ServiceException("未使用邮件模板时，主题和正文不能为空");
            }
            subject = bo.getSubject();
            content = bo.getContent();
        }

        // 发送（附件写入临时文件，发送完成后清理）
        List<File> fileList = new ArrayList<>();
        String messageId = null;
        try {
            if (files != null && files.length > 0) {
                for (MultipartFile file : files) {
                    File tempFile = new File(file.getOriginalFilename());
                    FileUtils.copyInputStreamToFile(file.getInputStream(), tempFile);
                    fileList.add(tempFile);
                }
            }
            messageId = MailUtils.send(account,
                    splitAddress(bo.getTo()),
                    splitAddress(bo.getCc()),
                    splitAddress(bo.getBcc()),
                    subject, content,
                    bo.getIsHtml() == null || bo.getIsHtml(),
                    fileList.toArray(new File[0]));
        } catch (Exception e) {
            saveLog(bo, accountEntity, subject, content, 1, e.getMessage(), null);
            throw new ServiceException("邮件发送失败：" + e.getMessage());
        } finally {
            for (File file : fileList) {
                if (file.exists()) {
                    file.delete();
                }
            }
        }
        saveLog(bo, accountEntity, subject, content, 0, null, messageId);
        return messageId;
    }

    /**
     * 解析发件账号实体（用于记录发送日志）
     */
    private MailAccountEntity resolveAccountEntity(Long accountId) {
        if (accountId != null) {
            MailAccountEntity entity = mailAccountMapper.selectById(accountId);
            if (entity == null) {
                throw new ServiceException("发件邮箱账号不存在: " + accountId);
            }
            return entity;
        }
        return mailAccountMapper.selectOne(new LambdaQueryWrapper<MailAccountEntity>()
                .eq(MailAccountEntity::getIsDefault, 1)
                .eq(MailAccountEntity::getStatus, 0)
                .last("limit 1"));
    }

    /**
     * 记录发送日志
     */
    private void saveLog(MailSendBo bo, MailAccountEntity accountEntity, String subject, String content,
                         int status, String errorMsg, String messageId) {
        MailLogEntity log = new MailLogEntity();
        if (accountEntity != null) {
            log.setAccountId(accountEntity.getId());
            log.setAccountName(accountEntity.getAccountName());
        }
        log.setToAddress(bo.getTo());
        log.setCcAddress(bo.getCc());
        log.setBccAddress(bo.getBcc());
        log.setSubject(subject);
        log.setContent(content);
        log.setBusinessType(StringUtils.isNotBlank(bo.getBusinessType()) ? bo.getBusinessType() : EmailBusinessType.DEFAULT);
        log.setTemplateCode(bo.getTemplateCode());
        log.setStatus(status);
        log.setErrorMsg(errorMsg);
        log.setMessageId(messageId);
        log.setSendTime(new Date());
        log.setCreateTime(new Date());
        mailLogMapper.insert(log);
    }

    /**
     * 将多个联系人转为列表，分隔符为逗号或者分号
     */
    private List<String> splitAddress(String addresses) {
        if (StrUtil.isBlank(addresses)) {
            return null;
        }
        if (StrUtil.contains(addresses, CharUtil.COMMA)) {
            return StrUtil.splitTrim(addresses, CharUtil.COMMA);
        }
        if (StrUtil.contains(addresses, ';')) {
            return StrUtil.splitTrim(addresses, ';');
        }
        List<String> result = new ArrayList<>();
        result.add(addresses.trim());
        return result;
    }
}
