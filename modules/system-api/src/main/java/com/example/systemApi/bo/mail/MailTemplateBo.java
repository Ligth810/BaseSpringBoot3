package com.example.systemApi.bo.mail;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 邮件模板新增/修改业务对象
 */
@Data
@Schema(description = "邮件模板新增/修改请求参数")
public class MailTemplateBo {

    @Schema(description = "主键（修改时必传，新增时不传）")
    @NotNull(message = "主键不能为空")
    private Long id;

    @Schema(description = "模板编码")
    @NotBlank(message = "模板编码不能为空")
    private String templateCode;

    @Schema(description = "模板名称")
    @NotBlank(message = "模板名称不能为空")
    private String templateName;

    @Schema(description = "发送场景（对应 EmailBusinessType 常量）")
    private String businessType;

    @Schema(description = "邮件主题（支持 ${xxx} 占位符）")
    @NotBlank(message = "邮件主题不能为空")
    private String subject;

    @Schema(description = "邮件正文HTML（支持 ${xxx} 占位符）")
    @NotBlank(message = "邮件正文不能为空")
    private String content;

    @Schema(description = "参数名说明（逗号分隔，如 code,operation）")
    private String params;

    @Schema(description = "状态（0启用 1停用）")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "备注")
    private String remark;
}
