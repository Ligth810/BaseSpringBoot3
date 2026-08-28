package com.example.user.pojo.dto.log;

import com.example.common.log.domain.LogEvent;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.user.pojo.Do.LogDo;
import io.github.linpeilie.annotations.AutoMapper;
import io.github.linpeilie.annotations.AutoMappers;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@Schema(description = "查询操作日志记录表Bo")
@AutoMappers({
        @AutoMapper(target = LogDo.class, reverseConvertGenerate = false),
        @AutoMapper(target = LogEvent.class)
})
public class LogDto extends PageParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "日志主键")
    private Long id;

    @Schema(description = "用户id")
    private String userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "用户级别")
    private Long userTypeDm;

    @Schema(description = "操作模块")
    private String title;

    @Schema(description = "操作的具体描述")
    private String actStr;

    @Schema(description = "业务类型")
    private Integer businessType;

    @Schema(description = "请求方法")
    private String method;

    @Schema(description = "请求方式")
    private String requestMethod;

    @Schema(description = "操作类别")
    private Integer operatorType;

    @Schema(description = "请求url")
    private String url;

    @Schema(description = "操作地址")
    private String ip;

    @Schema(description = "操作地点")
    private String location;

    @Schema(description = "请求参数")
    private String param;

    @Schema(description = "返回参数")
    private String jsonResult;

    @Schema(description = "操作状态")
    private Integer status;

    @Schema(description = "错误消息")
    private String errorMsg;

    @Schema(description = "操作时间")
    private Date time;

    @Schema(description = "消耗时间")
    private Long costTime;

    @Schema(description = "开始时间")
    private Date startTime;

    @Schema(description = "结束时间")
    private Date endTime;

    @Schema(description = "查询关键词")
    private String keyword;
}
