package com.example.systemApi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 邮件发送记录实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "sys_mail_log")
@Schema(description = "邮件发送记录实体")
public class SysMailLogEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键", name = "id", implementation = Long.class)
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 邮箱账号ID
     */
    @Schema(description = "使用的邮箱账号ID", name = "accountId", implementation = Long.class)
    private Long accountId;
    /**
     * 邮箱账号名称
     */
    @Schema(description = "使用的邮箱账号名称", name = "accountName", implementation = String.class)
    private String accountName;
    /**
     * 收件人
     */
    @Schema(description = "收件人（多个逗号分隔）", name = "toAddress", implementation = String.class)
    private String toAddress;
    /**
     * 抄送人
     */
    @Schema(description = "抄送人", name = "ccAddress", implementation = String.class)
    private String ccAddress;
    /**
     * 密送人
     */
    @Schema(description = "密送人", name = "bccAddress", implementation = String.class)
    private String bccAddress;
    /**
     * 邮件主题
     */
    @Schema(description = "邮件主题", name = "subject", implementation = String.class)
    private String subject;
    /**
     * 邮件正文
     */
    @Schema(description = "邮件正文", name = "content", implementation = String.class)
    private String content;
    /**
     * 发送场景
     */
    @Schema(description = "发送场景", name = "businessType", implementation = String.class)
    private String businessType;
    /**
     * 使用的模板编码
     */
    @Schema(description = "使用的模板编码", name = "templateCode", implementation = String.class)
    private String templateCode;
    /**
     * 发送结果
     */
    @Schema(description = "发送结果（0成功 1失败）", name = "status", implementation = Integer.class)
    private Integer status;
    /**
     * 失败原因
     */
    @Schema(description = "失败原因", name = "errorMsg", implementation = String.class)
    private String errorMsg;
    /**
     * 邮件 messageId
     */
    @Schema(description = "邮件 messageId", name = "messageId", implementation = String.class)
    private String messageId;
    /**
     * 发送时间
     */
    @Schema(description = "发送时间", name = "sendTime", implementation = LocalDateTime.class)
    private LocalDateTime sendTime;
    /**
     * 创建时间
     */
    @Schema(description = "创建时间", name = "createTime", implementation = LocalDateTime.class)
    private LocalDateTime createTime;
}
