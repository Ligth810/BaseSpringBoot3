package com.example.systemApi.bo.mail;

import com.example.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 邮件发送记录分页查询业务对象
 */
@Data
@Schema(description = "邮件发送记录分页查询请求参数")
public class MailLogQueryBo extends PageParam {

    @Schema(description = "收件人邮箱（模糊查询）")
    private String toAddress;

    @Schema(description = "发送场景")
    private String businessType;

    @Schema(description = "使用的模板编码")
    private String templateCode;

    @Schema(description = "发送结果（0成功 1失败）")
    private Integer status;
}
