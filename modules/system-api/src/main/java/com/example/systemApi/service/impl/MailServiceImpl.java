package com.example.systemApi.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.example.common.core.constant.GlobalConstants;
import com.example.common.core.constant.RegexConstants;
import com.example.common.core.exception.ServiceException;
import com.example.common.core.utils.BeanCopyUtils;
import com.example.common.core.utils.StringUtils;
import com.example.common.mail.config.properties.MailProperties;
import com.example.systemApi.bo.mail.MailSendBo;
import com.example.systemApi.bo.mail.MailTemplateBo;
import com.example.systemApi.bo.mail.SendEmailCodeBo;
import com.example.systemApi.entity.SysMailTemplateEntity;
import com.example.systemApi.mapper.SysMailTemplateMapper;
import com.example.systemApi.service.MailService;
import com.example.common.mail.utils.EmailTemplateUtil;
import com.example.common.core.domain.R;
import com.example.common.mail.constant.EmailBusinessType;
import com.example.common.mail.utils.MailUtils;
import com.example.common.core.constant.Constants;
import com.example.common.redis.utils.RedisUtils;
import com.example.systemApi.service.SysMailLogUtilService;
import jakarta.annotation.Resource;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class MailServiceImpl implements MailService {

    @Resource
    private MailProperties mailProperties;

    @Resource
    private SysMailLogUtilService sysMailLogUtilService;

    @Resource
    private SysMailTemplateMapper sysMailTemplateMapper;

    @Override
    public R<String> sendVerificationCode(SendEmailCodeBo bo) {
        if (!mailProperties.getEnabled()) {
            return R.fail("当前系统没有开启邮箱功能！");
        }
        String email = bo.getEmail();
        String businessType = StrUtil.isNotBlank(bo.getBusinessType()) ? bo.getBusinessType() : EmailBusinessType.DEFAULT;
        String frequencyKey  = GlobalConstants.CAPTCHA_EXPIRATION_KEY + email;
        Boolean hasFrequencyKey = RedisUtils.hasKey(frequencyKey);
        // 检查发送频率 - 如果需要保留，可以基于邮箱限制
        if (hasFrequencyKey) {
            return R.fail("发送过于频繁，请稍后再试");
        }
        // 生成验证码
        String code = RandomUtil.randomNumbers(6);
        // 构建邮件内容
        String emailContent = EmailTemplateUtil.buildEmailContent(code, businessType);
        String emailSubject = EmailTemplateUtil.buildEmailSubject(businessType);
        // 发送邮件
        String messageId = MailUtils.sendHtml(email, emailSubject, emailContent);
        if (StrUtil.isNotBlank(messageId)) {
            // 保存验证码到Redis
            String redisKey = GlobalConstants.CAPTCHA_CODE_KEY + email;
            RedisUtils.setCacheObject(redisKey, code, Duration.ofMinutes(Constants.CAPTCHA_EXPIRATION));
            // 设置发送频率限制
            String lockKey = GlobalConstants.CAPTCHA_EXPIRATION_KEY + email;
            RedisUtils.setCacheObject(lockKey, "1", Duration.ofMinutes(Constants.CAPTCHA_SMSSENDINTERVAL));
            return R.ok("验证码发送成功", messageId);
        } else {
            return R.fail("验证码发送失败");
        }
    }

    @Override
    public R<String> verifyCode(String email, String code, String businessType) {
        if (StrUtil.isBlank(email) || StrUtil.isBlank(code)) {
            return R.fail("邮箱或验证码不能为空");
        }
        String redisKey = GlobalConstants.CAPTCHA_CODE_KEY + email;
        String storedCode = RedisUtils.getCacheObject(redisKey);
        if (StrUtil.isBlank(storedCode)) {
            return R.fail("验证码已过期或不存在");
        }
        if (!code.equals(storedCode)) {
            return R.fail("验证码不正确");
        }
        // 验证成功后删除验证码（防止重复使用）
        RedisUtils.deleteObject(redisKey);
        return R.ok("验证成功");
    }

    @Override
    public boolean checkCodeExists(String email, String businessType) {
        String redisKey = GlobalConstants.CAPTCHA_CODE_KEY + email;
        String storedCode = RedisUtils.getCacheObject(redisKey);
        return StrUtil.isNotBlank(storedCode);
    }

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
            sysMailLogUtilService.saveLog(bo, subject, content, errorMsg == null ? 0 : 1, errorMsg, messageId);
        }
        return R.ok("邮件发送成功", messageId);
    }

    @Override
    public R<String> add(MailTemplateBo bo) {
        if (sysMailTemplateMapper.countByCode(bo.getTemplateCode(), null) > 0) {
            return R.fail("模板编码已存在: " + bo.getTemplateCode());
        }
        SysMailTemplateEntity entity = BeanCopyUtils.copy(bo, SysMailTemplateEntity.class);
        entity.setId(null);
        entity.setCreateTime(LocalDateTime.now());
        sysMailTemplateMapper.insert(entity);
        return R.ok("新增成功");
    }

    @Override
    public R<String> update(MailTemplateBo bo) {
        if (sysMailTemplateMapper.selectById(bo.getId()) == null) {
            return R.fail("邮件模板不存在");
        }
        if (sysMailTemplateMapper.countByCode(bo.getTemplateCode(), bo.getId()) > 0) {
            return R.fail("模板编码已存在: " + bo.getTemplateCode());
        }
        SysMailTemplateEntity entity = BeanCopyUtils.copy(bo, SysMailTemplateEntity.class);
        entity.setUpdateTime(LocalDateTime.now());
        sysMailTemplateMapper.updateById(entity);
        return R.ok("修改成功");
    }

    @Override
    public String[] renderByCode(String templateCode, Map<String, String> params) {
        SysMailTemplateEntity entity = sysMailTemplateMapper.selectEnabledByCode(templateCode);
        if (entity == null) {
            throw new ServiceException("邮件模板不存在或已停用: " + templateCode);
        }
        String subject = render(entity.getSubject(), params);
        String content = render(entity.getContent(), params);
        // 渲染后仍存在占位符说明参数缺失
        String text = subject + content;
        String missing;
        if (StringUtils.isBlank(text)) {
            missing = "";
        } else {
            Matcher matcher = Pattern.compile(RegexConstants.PLACEHOLDER).matcher(text);
            StringBuilder names = new StringBuilder();
            while (matcher.find()) {
                if (!names.isEmpty()) {
                    names.append(",");
                }
                names.append(matcher.group(1).trim());
            }
            missing = names.toString();
        }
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
}