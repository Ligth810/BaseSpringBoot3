package com.example.mailManager.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.Date;

/**
 * 邮件发送记录视图对象
 */
@Data
@Schema(description = "邮件发送记录视图对象")
public class MailLogVo {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "使用的邮箱账号ID")
    private Long accountId;

    @Schema(description = "使用的邮箱账号名称")
    private String accountName;

    @Schema(description = "收件人（多个逗号分隔）")
    private String toAddress;

    @Schema(description = "抄送人")
    private String ccAddress;

    @Schema(description = "密送人")
    private String bccAddress;

    @Schema(description = "邮件主题")
    private String subject;

    @Schema(description = "邮件正文")
    private String content;

    @Schema(description = "发送场景")
    private String businessType;

    @Schema(description = "使用的模板编码")
    private String templateCode;

    @Schema(description = "发送结果（0成功 1失败）")
    private Integer status;

    @Schema(description = "失败原因")
    private String errorMsg;

    @Schema(description = "邮件 messageId")
    private String messageId;

    @Schema(description = "发送时间")
    private Date sendTime;

    @Schema(description = "创建时间")
    private Date createTime;
}
