package com.example.mailManager.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 邮件发送记录分页查询业务对象
 */
@Data
@Schema(description = "邮件发送记录分页查询请求参数")
public class MailLogQueryBo {

    @Schema(description = "当前页码")
    private Integer pageNum = 1;

    @Schema(description = "每页显示记录数")
    private Integer pageSize = 10;

    @Schema(description = "收件人邮箱（模糊查询）")
    private String toAddress;

    @Schema(description = "发送场景")
    private String businessType;

    @Schema(description = "使用的模板编码")
    private String templateCode;

    @Schema(description = "发件邮箱账号ID")
    private Long accountId;

    @Schema(description = "发送结果（0成功 1失败）")
    private Integer status;
}
