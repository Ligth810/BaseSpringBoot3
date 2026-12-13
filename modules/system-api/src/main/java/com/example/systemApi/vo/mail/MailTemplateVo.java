package com.example.systemApi.vo.mail;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 邮件模板视图对象
 */
@Data
@Schema(description = "邮件模板视图对象")
public class MailTemplateVo {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "模板编码")
    private String templateCode;

    @Schema(description = "模板名称")
    private String templateName;

    @Schema(description = "发送场景")
    private String businessType;

    @Schema(description = "邮件主题（支持 ${xxx} 占位符）")
    private String subject;

    @Schema(description = "邮件正文HTML（支持 ${xxx} 占位符）")
    private String content;

    @Schema(description = "参数名说明（逗号分隔）")
    private String params;

    @Schema(description = "状态（0启用 1停用）")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
