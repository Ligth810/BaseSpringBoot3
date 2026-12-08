package com.example.mailManager.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.Date;

/**
 * 邮箱账号视图对象（不含授权码）
 */
@Data
@Schema(description = "邮箱账号视图对象")
public class MailAccountVo {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "账号名称")
    private String accountName;

    @Schema(description = "SMTP服务器地址")
    private String host;

    @Schema(description = "SMTP端口")
    private Integer port;

    @Schema(description = "是否启用SSL（0否 1是）")
    private Integer sslEnable;

    @Schema(description = "是否启用STARTTLS（0否 1是）")
    private Integer starttlsEnable;

    @Schema(description = "SMTP登录用户名（邮箱地址）")
    private String username;

    @Schema(description = "发件人邮箱")
    private String fromAddress;

    @Schema(description = "是否默认账号（0否 1是）")
    private Integer isDefault;

    @Schema(description = "状态（0启用 1停用）")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新时间")
    private Date updateTime;
}
