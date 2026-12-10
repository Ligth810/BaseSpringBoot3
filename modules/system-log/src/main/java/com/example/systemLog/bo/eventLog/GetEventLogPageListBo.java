package com.example.systemLog.bo.eventLog;

import com.example.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "获取日志数据Bo")
public class GetEventLogPageListBo extends PageParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "类型")
    private String type;

    @Schema(description = "用户类型")
    private Long userTypeDm;

    @Schema(description = "日志级别")
    private String logRate;

    @Schema(description = "时间")
    private String time;

    @Schema(description = "关键字")
    private String keyword;
}
