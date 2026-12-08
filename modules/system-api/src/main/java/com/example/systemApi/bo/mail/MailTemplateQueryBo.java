package com.example.systemApi.bo.mail;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 邮件模板分页查询业务对象
 */
@Data
@Schema(description = "邮件模板分页查询请求参数")
public class MailTemplateQueryBo {

    @Schema(description = "当前页码")
    private Integer pageNum = 1;

    @Schema(description = "每页显示记录数")
    private Integer pageSize = 10;

    @Schema(description = "模板名称（模糊查询）")
    private String templateName;

    @Schema(description = "模板编码（精确查询）")
    private String templateCode;

    @Schema(description = "发送场景")
    private String businessType;

    @Schema(description = "状态（0启用 1停用）")
    private Integer status;
}
