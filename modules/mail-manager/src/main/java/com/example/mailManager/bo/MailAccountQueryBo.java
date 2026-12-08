package com.example.mailManager.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 邮箱账号分页查询业务对象
 */
@Data
@Schema(description = "邮箱账号分页查询请求参数")
public class MailAccountQueryBo {

    @Schema(description = "当前页码")
    private Integer pageNum = 1;

    @Schema(description = "每页显示记录数")
    private Integer pageSize = 10;

    @Schema(description = "账号名称（模糊查询）")
    private String accountName;

    @Schema(description = "状态（0启用 1停用）")
    private Integer status;
}
