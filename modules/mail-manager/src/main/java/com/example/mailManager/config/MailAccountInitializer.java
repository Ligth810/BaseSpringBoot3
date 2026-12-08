package com.example.mailManager.config;

import com.example.common.core.utils.StringUtils;
import com.example.common.core.utils.encrypt.SM4.Sm4Utils;
import com.example.mailManager.entity.MailAccountEntity;
import com.example.mailManager.entity.MailTemplateEntity;
import com.example.mailManager.mapper.MailAccountMapper;
import com.example.mailManager.mapper.MailTemplateMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import java.util.Date;

/**
 * 邮箱账号初始化器
 * 首次启动（账号表为空）时自动导入：
 * 1. spring.mail 配置的默认账号（QQ邮箱）
 * 2. .env 中的 MAIL_163_* 163 邮箱账号
 * 并预置通用邮件模板
 */
@Slf4j
@Component
public class MailAccountInitializer implements ApplicationRunner {

    @Autowired
    private MailAccountMapper mailAccountMapper;

    @Autowired
    private MailTemplateMapper mailTemplateMapper;

    @Autowired
    private Environment environment;

    @Override
    public void run(ApplicationArguments args) {
        try {
            Long count = mailAccountMapper.selectCount(null);
            if (count == null || count == 0) {
                seedAccounts();
            }
            Long templateCount = mailTemplateMapper.selectCount(null);
            if (templateCount == null || templateCount == 0) {
                seedTemplates();
            }
        } catch (Exception e) {
            log.error("邮箱账号初始化失败", e);
        }
    }

    /**
     * 导入 spring.mail 配置账号与 .env 163 账号
     */
    private void seedAccounts() {
        Date now = new Date();
        // QQ 邮箱：来自 spring.mail 配置
        String qqHost = environment.getProperty("spring.mail.host");
        String qqUser = environment.getProperty("spring.mail.username");
        String qqPass = environment.getProperty("spring.mail.password");
        if (StringUtils.isNotBlank(qqHost) && StringUtils.isNotBlank(qqUser) && StringUtils.isNotBlank(qqPass)) {
            MailAccountEntity qq = new MailAccountEntity();
            qq.setAccountName("QQ邮箱");
            qq.setHost(qqHost);
            qq.setPort(environment.getProperty("spring.mail.port", Integer.class, 465));
            qq.setSslEnable("true".equalsIgnoreCase(environment.getProperty("spring.mail.ssl-enable", "true")) ? 1 : 0);
            qq.setStarttlsEnable("true".equalsIgnoreCase(environment.getProperty("spring.mail.starttls-enable", "false")) ? 1 : 0);
            qq.setUsername(qqUser);
            qq.setPassword(encrypt(qqPass));
            qq.setFromAddress(environment.getProperty("spring.mail.from", qqUser));
            qq.setIsDefault(1);
            qq.setStatus(0);
            qq.setRemark("启动自动导入：来自 spring.mail 配置");
            qq.setCreateTime(now);
            mailAccountMapper.insert(qq);
            log.info("已自动导入 spring.mail 配置邮箱账号: {}", qqUser);
        }
        // 163 邮箱：来自 .env（MAIL_163_*）
        String host163 = environment.getProperty("MAIL_163_HOST");
        String user163 = environment.getProperty("MAIL_163_USERNAME");
        String pass163 = environment.getProperty("MAIL_163_PASSWORD");
        if (StringUtils.isNotBlank(host163) && StringUtils.isNotBlank(user163) && StringUtils.isNotBlank(pass163)) {
            MailAccountEntity mail163 = new MailAccountEntity();
            mail163.setAccountName("163邮箱");
            mail163.setHost(host163);
            mail163.setPort(environment.getProperty("MAIL_163_PORT", Integer.class, 465));
            mail163.setSslEnable("true".equalsIgnoreCase(environment.getProperty("MAIL_163_SSL", "true")) ? 1 : 0);
            mail163.setStarttlsEnable("true".equalsIgnoreCase(environment.getProperty("MAIL_163_STARTTLS", "false")) ? 1 : 0);
            mail163.setUsername(user163);
            mail163.setPassword(encrypt(pass163));
            mail163.setFromAddress(environment.getProperty("MAIL_163_FROM", user163));
            mail163.setIsDefault(0);
            mail163.setStatus(0);
            mail163.setRemark("启动自动导入：来自 .env 配置");
            mail163.setCreateTime(now);
            mailAccountMapper.insert(mail163);
            log.info("已自动导入 .env 163 邮箱账号: {}", user163);
        }
    }

    /**
     * 预置通用邮件模板（验证码 / 系统通知）
     */
    private void seedTemplates() {
        Date now = new Date();
        MailTemplateEntity verifyCode = new MailTemplateEntity();
        verifyCode.setTemplateCode("VERIFY_CODE");
        verifyCode.setTemplateName("通用验证码模板");
        verifyCode.setBusinessType("DEFAULT");
        verifyCode.setSubject("邮箱验证码");
        verifyCode.setContent("""
            <h2 style="margin: 5px 0px;">
                <font color="#333333" style="line-height: 20px;">
                    <font style="line-height: 22px;" size="4">尊敬的用户：</font>
                </font>
            </h2>
            <p>您好！您正在进行${operation}操作，验证码为：<font color="#ff8c00">${code}</font>，有效期5分钟，请尽快填写验证码完成操作！</p><br>
            <div style="width:100%;margin:0 auto;">
                <div style="padding:10px 10px 0;border-top:1px solid #ccc;color:#747474;margin-bottom:20px;line-height:1.3em;font-size:12px;">
                    <p>此为系统邮件，请勿回复</p>
                </div>
            </div>
            """);
        verifyCode.setParams("code,operation");
        verifyCode.setStatus(0);
        verifyCode.setRemark("预置模板：验证码场景（占位符 operation、code）");
        verifyCode.setCreateTime(now);
        mailTemplateMapper.insert(verifyCode);

        MailTemplateEntity notice = new MailTemplateEntity();
        notice.setTemplateCode("SYSTEM_NOTICE");
        notice.setTemplateName("系统通知模板");
        notice.setBusinessType("DEFAULT");
        notice.setSubject("${title}");
        notice.setContent("""
            <h2 style="margin: 5px 0px;">
                <font color="#333333" style="line-height: 20px;">
                    <font style="line-height: 22px;" size="4">尊敬的用户：</font>
                </font>
            </h2>
            <p>${content}</p><br>
            <div style="width:100%;margin:0 auto;">
                <div style="padding:10px 10px 0;border-top:1px solid #ccc;color:#747474;margin-bottom:20px;line-height:1.3em;font-size:12px;">
                    <p>此为系统邮件，请勿回复</p>
                </div>
            </div>
            """);
        notice.setParams("title,content");
        notice.setStatus(0);
        notice.setRemark("预置模板：系统通知场景（占位符 title、content）");
        notice.setCreateTime(now);
        mailTemplateMapper.insert(notice);
    }

    private String encrypt(String plain) {
        try {
            return Sm4Utils.encrypt(plain);
        } catch (Exception e) {
            throw new IllegalStateException("授权码加密失败", e);
        }
    }
}
