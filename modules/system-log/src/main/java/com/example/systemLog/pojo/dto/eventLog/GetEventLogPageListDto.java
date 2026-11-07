package com.example.systemLog.pojo.dto.eventLog;

import com.example.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "获取日志数据dto")
public class GetEventLogPageListDto extends PageParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "类型")
    private String type;

    @Schema(description = "关键字")
    private String keyword;
}
