package com.example.mailManager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.Date;

/**
 * 邮箱账号实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "sys_mail_account")
@Schema(description = "邮箱账号实体")
public class MailAccountEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键", name = "id", implementation = Long.class)
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 账号名称
     */
    @Schema(description = "账号名称（如：QQ邮箱、163邮箱）", name = "accountName", implementation = String.class)
    private String accountName;
    /**
     * SMTP服务器地址
     */
    @Schema(description = "SMTP服务器地址", name = "host", implementation = String.class)
    private String host;
    /**
     * SMTP端口
     */
    @Schema(description = "SMTP端口", name = "port", implementation = Integer.class)
    private Integer port;
    /**
     * 是否启用SSL
     */
    @Schema(description = "是否启用SSL（0否 1是）", name = "sslEnable", implementation = Integer.class)
    private Integer sslEnable;
    /**
     * 是否启用STARTTLS
     */
    @Schema(description = "是否启用STARTTLS（0否 1是）", name = "starttlsEnable", implementation = Integer.class)
    private Integer starttlsEnable;
    /**
     * SMTP登录用户名
     */
    @Schema(description = "SMTP登录用户名（邮箱地址）", name = "username", implementation = String.class)
    private String username;
    /**
     * 授权码（SM4加密存储）
     */
    @Schema(description = "授权码（SM4加密存储）", name = "password", implementation = String.class)
    private String password;
    /**
     * 发件人邮箱
     */
    @Schema(description = "发件人邮箱（RFC-822）", name = "fromAddress", implementation = String.class)
    private String fromAddress;
    /**
     * 是否默认账号
     */
    @Schema(description = "是否默认账号（0否 1是）", name = "isDefault", implementation = Integer.class)
    private Integer isDefault;
    /**
     * 状态
     */
    @Schema(description = "状态（0启用 1停用）", name = "status", implementation = Integer.class)
    private Integer status;
    /**
     * 备注
     */
    @Schema(description = "备注", name = "remark", implementation = String.class)
    private String remark;
    /**
     * 创建时间
     */
    @Schema(description = "创建时间", name = "createTime", implementation = Date.class)
    private Date createTime;
    /**
     * 更新时间
     */
    @Schema(description = "更新时间", name = "updateTime", implementation = Date.class)
    private Date updateTime;
}
