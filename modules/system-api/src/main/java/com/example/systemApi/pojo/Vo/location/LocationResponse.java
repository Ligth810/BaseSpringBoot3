package com.example.systemApi.pojo.Vo.location;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "腾讯定位返回参数")
public class LocationResponse {

    @Schema(description = "状态码")
    private Integer status;

    @Schema(description = "状态描述")
    private String message;

    @Schema(description = "请求ID")
    @JsonProperty("request_id")
    private String requestId;

    @Schema(description = "定位结果")
    private LocationVo result;
}