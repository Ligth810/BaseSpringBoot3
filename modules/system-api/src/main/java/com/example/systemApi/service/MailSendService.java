package com.example.systemApi.service;

import com.example.common.core.domain.R;
import com.example.systemApi.bo.mail.MailSendBo;
import com.example.systemApi.bo.mail.MailTemplateBo;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

/**
 * 邮件发送服务接口（支持自定义模板选择，使用配置文件默认邮箱发送）
 */
public interface MailSendService {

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
