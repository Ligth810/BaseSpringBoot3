package com.example.mailManager.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 邮箱账号新增/修改业务对象
 */
@Data
@Schema(description = "邮箱账号新增/修改请求参数")
public class MailAccountBo {

    @Schema(description = "主键（修改时必传，新增时不传）")
    private Long id;

    @Schema(description = "账号名称")
    @NotBlank(message = "账号名称不能为空")
    private String accountName;

    @Schema(description = "SMTP服务器地址")
    @NotBlank(message = "SMTP服务器地址不能为空")
    private String host;

    @Schema(description = "SMTP端口")
    @NotNull(message = "SMTP端口不能为空")
    private Integer port;

    @Schema(description = "是否启用SSL（0否 1是）")
    private Integer sslEnable;

    @Schema(description = "是否启用STARTTLS（0否 1是）")
    private Integer starttlsEnable;

    @Schema(description = "SMTP登录用户名（邮箱地址）")
    @NotBlank(message = "SMTP登录用户名不能为空")
    private String username;

    @Schema(description = "授权码（修改时留空表示不修改密码）")
    private String password;

    @Schema(description = "发件人邮箱")
    @NotBlank(message = "发件人邮箱不能为空")
    private String fromAddress;

    @Schema(description = "是否设为默认账号（0否 1是）")
    private Integer isDefault;

    @Schema(description = "状态（0启用 1停用）")
    private Integer status;

    @Schema(description = "备注")
    private String remark;
}
