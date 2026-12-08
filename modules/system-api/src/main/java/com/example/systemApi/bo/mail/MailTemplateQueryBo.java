package com.example.systemApi.bo.mail;

import com.example.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 邮件模板分页查询业务对象
 */
@Data
@Schema(description = "邮件模板分页查询请求参数")
public class MailTemplateQueryBo extends PageParam {

    @Schema(description = "模板名称（模糊查询）")
    private String templateName;

    @Schema(description = "模板编码（精确查询）")
    private String templateCode;

    @Schema(description = "发送场景")
    private String businessType;

    @Schema(description = "状态（0启用 1停用）")
    private Integer status;
}
