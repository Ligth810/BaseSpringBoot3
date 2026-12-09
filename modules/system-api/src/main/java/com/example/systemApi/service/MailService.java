package com.example.systemApi.service;

import com.example.common.core.domain.R;
import com.example.systemApi.bo.mail.MailSendBo;
import com.example.systemApi.bo.mail.MailTemplateBo;
import com.example.systemApi.bo.mail.SendEmailCodeBo;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 邮件验证码服务接口
 */
public interface MailService {

    /**
     * 发送验证码邮件
     * @param bo 发送请求参数
     * @return 发送结果
     */
    R<String> sendVerificationCode(SendEmailCodeBo bo);

    /**
     * 验证邮箱验证码
     * @param email 邮箱地址
     * @param code 验证码
     * @param businessType 业务类型
     * @return 验证结果
     */
    R<String> verifyCode(String email, String code, String businessType);

    /**
     * 检查验证码是否存在
     * @param email 邮箱地址
     * @param businessType 业务类型
     * @return 是否存在
     */
    boolean checkCodeExists(String email, String businessType);

    /**
     * 发送邮件（可选模板渲染，发送记录自动落库）
     * @param bo 发送参数
     * @param files 附件（可为空）
     * @return messageId
     */
    R<String> send(MailSendBo bo, MultipartFile[] files);

    /**
     * 新增邮件模板
     * @param bo 模板参数
     * @return 是否成功
     */
    R<String> add(MailTemplateBo bo);

    /**
     * 修改邮件模板
     * @param bo 模板参数
     * @return 是否成功
     */
    R<String> update(MailTemplateBo bo);

    /**
     * 按模板编码渲染主题和正文（不发送邮件）
     * @param templateCode 模板编码
     * @param params 占位符参数
     * @return [渲染主题, 渲染正文]
     */
    String[] renderByCode(String templateCode, Map<String, String> params);
}