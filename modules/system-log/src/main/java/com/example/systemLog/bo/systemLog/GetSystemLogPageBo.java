package com.example.systemLog.bo.systemLog;

import com.example.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

@Data
@Schema(description = "查询操作日志记录表Bo")
public class GetSystemLogPageBo extends PageParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户级别")
    private Long userTypeDm;

    @Schema(description = "操作模块")
    private String title;

    @Schema(description = "业务类型")
    private Integer businessType;

    @Schema(description = "请求方式")
    private String requestMethod;

    @Schema(description = "操作状态")
    private Integer status;

    @Schema(description = "操作时间")
    private Date time;

    @Schema(description = "日志级别")
    private String rate;
}
