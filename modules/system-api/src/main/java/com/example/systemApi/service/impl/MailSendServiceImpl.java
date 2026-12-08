package com.example.systemApi.service.impl;

import cn.hutool.core.util.StrUtil;
import com.example.common.core.domain.R;
import com.example.common.core.exception.ServiceException;
import com.example.common.core.utils.BeanCopyUtils;
import com.example.common.core.utils.StringUtils;
import com.example.common.mail.config.properties.MailProperties;
import com.example.common.mail.utils.MailUtils;
import com.example.systemApi.bo.mail.MailSendBo;
import com.example.systemApi.bo.mail.MailTemplateBo;
import com.example.systemApi.entity.MailLogEntity;
import com.example.systemApi.entity.MailTemplateEntity;
import com.example.systemApi.mapper.MailLogMapper;
import com.example.systemApi.mapper.MailTemplateMapper;
import com.example.systemApi.service.MailSendService;
import jakarta.annotation.Resource;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class MailSendServiceImpl implements MailSendService {

    @Resource
    private MailLogMapper mailLogMapper;

    @Resource
    private MailProperties mailProperties;

    @Resource
    private MailTemplateMapper mailTemplateMapper;

    /**
     * 占位符格式：${key}
     */
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\$\\{(.+?)}");

    @Override
    public R<String> send(MailSendBo bo, MultipartFile[] files) {
        // 解析主题与正文：使用模板时按占位符渲染，否则直发
        String subject;
        String content;
        if (StrUtil.isNotBlank(bo.getTemplateCode())) {
            String[] rendered = renderByCode(bo.getTemplateCode(), bo.getParams());
            subject = rendered[0];
            content = rendered[1];
        } else {
            if (StrUtil.isBlank(bo.getSubject()) || StrUtil.isBlank(bo.getContent())) {
                return R.fail("不使用模板时邮件主题和正文不能为空");
            }
            subject = bo.getSubject();
            content = bo.getContent();
        }
        // 附件落盘临时文件（hutool 发送基于文件）
        List<File> tempFiles = new ArrayList<>();
        if (files != null && files.length > 0) {
            try {
                for (MultipartFile file : files) {
                    File temp = new File(System.getProperty("java.io.tmpdir"), System.nanoTime() + "_" + file.getOriginalFilename());
                    FileUtils.copyInputStreamToFile(file.getInputStream(), temp);
                    tempFiles.add(temp);
                }
            } catch (IOException e) {
                for (File file : tempFiles) {
                    if (file.exists()) {
                        file.delete();
                    }
                }
                throw new ServiceException("附件处理失败: " + e.getMessage());
            }
        }
        // 发送（失败记录日志后返回失败）
        String messageId = null;
        String errorMsg = null;
        try {
            messageId = MailUtils.send(bo.getTo(), bo.getCc(), bo.getBcc(), subject, content, Boolean.TRUE.equals(bo.getIsHtml()), tempFiles.toArray(new File[0]));
        } catch (Exception e) {
            errorMsg = e.getMessage();
            return R.fail("邮件发送失败: " + errorMsg);
        } finally {
            // 发送记录落库（无论成功失败）
            saveLog(bo, subject, content, errorMsg == null ? 0 : 1, errorMsg, messageId);
        }
        return R.ok("邮件发送成功", messageId);
    }

    /**
     * 发送记录落库
     */
    private void saveLog(MailSendBo bo, String subject, String content, int status, String errorMsg, String messageId) {
        MailLogEntity logEntity = new MailLogEntity();
        // 使用配置文件默认邮箱，account_name 记录发件邮箱地址
        logEntity.setAccountName(StrUtil.isNotBlank(mailProperties.getFrom())
                ? mailProperties.getFrom() : mailProperties.getUsername());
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
        logEntity.setSendTime(new Date());
        logEntity.setCreateTime(new Date());
        mailLogMapper.insert(logEntity);
    }

    @Override
    public R<String> add(MailTemplateBo bo) {
        if (mailTemplateMapper.countByCode(bo.getTemplateCode(), null) > 0) {
            return R.fail("模板编码已存在: " + bo.getTemplateCode());
        }
        MailTemplateEntity entity = BeanCopyUtils.copy(bo, MailTemplateEntity.class);
        entity.setId(null);
        entity.setCreateTime(new Date());
        mailTemplateMapper.insert(entity);
        return R.ok("新增成功");
    }

    @Override
    public R<String> update(MailTemplateBo bo) {
        if (mailTemplateMapper.selectById(bo.getId()) == null) {
            return R.fail("邮件模板不存在");
        }
        if (mailTemplateMapper.countByCode(bo.getTemplateCode(), bo.getId()) > 0) {
            return R.fail("模板编码已存在: " + bo.getTemplateCode());
        }
        MailTemplateEntity entity = BeanCopyUtils.copy(bo, MailTemplateEntity.class);
        entity.setUpdateTime(new Date());
        mailTemplateMapper.updateById(entity);
        return R.ok("修改成功");
    }

    @Override
    public String[] renderByCode(String templateCode, Map<String, String> params) {
        MailTemplateEntity entity = mailTemplateMapper.selectEnabledByCode(templateCode);
        if (entity == null) {
            throw new ServiceException("邮件模板不存在或已停用: " + templateCode);
        }
        String subject = render(entity.getSubject(), params);
        String content = render(entity.getContent(), params);
        // 渲染后仍存在占位符说明参数缺失
        String missing = findPlaceholders(subject + content);
        if (StringUtils.isNotBlank(missing)) {
            throw new ServiceException("模板参数缺失: " + missing);
        }
        return new String[]{subject, content};
    }

    /**
     * 替换 ${key} 占位符
     */
    private String render(String text, Map<String, String> params) {
        if (StringUtils.isBlank(text) || params == null || params.isEmpty()) {
            return text;
        }
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null) {
                text = text.replace("${" + entry.getKey() + "}", entry.getValue());
            }
        }
        return text;
    }

    /**
     * 查找文本中剩余的占位符参数名，逗号分隔返回
     */
    private String findPlaceholders(String text) {
        if (StringUtils.isBlank(text)) {
            return "";
        }
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(text);
        StringBuilder names = new StringBuilder();
        while (matcher.find()) {
            if (!names.isEmpty()) {
                names.append(",");
            }
            names.append(matcher.group(1).trim());
        }
        return names.toString();
    }
}
