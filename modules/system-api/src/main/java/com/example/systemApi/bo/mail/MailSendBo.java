package com.example.systemApi.bo.mail;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.Map;

/**
 * 邮件发送业务对象（支持自定义模板选择）
 * 使用模板时按占位符参数渲染主题正文；不使用模板时直发主题/正文
 */
@Data
@Schema(description = "邮件发送请求参数")
public class MailSendBo {

    @Schema(description = "收件人邮箱（多个用,或;分隔）")
    @NotBlank(message = "收件人不能为空")
    private String to;

    @Schema(description = "抄送人邮箱（多个用,或;分隔）")
    private String cc;

    @Schema(description = "密送人邮箱（多个用,或;分隔）")
    private String bcc;

    @Schema(description = "邮件模板编码（不传模板时必须传主题和正文）")
    private String templateCode;

    @Schema(description = "发送场景（对应 EmailBusinessType 常量）")
    private String businessType;

    @Schema(description = "模板占位符参数（key 对应模板中的 ${key}）")
    private Map<String, String> params;

    @Schema(description = "邮件主题（不使用模板时必填）")
    private String subject;

    @Schema(description = "邮件正文HTML（不使用模板时必填）")
    private String content;

    @Schema(description = "是否HTML格式（默认true）")
    private Boolean isHtml = true;
}
