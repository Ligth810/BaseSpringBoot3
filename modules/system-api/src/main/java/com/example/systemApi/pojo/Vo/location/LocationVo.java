package com.example.systemApi.pojo.Vo.location;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "腾讯定位返回参数")
public class LocationVo {

    @Schema(description = "IP地址")
    private String ip;

    @Schema(description = "经纬度")
    private Location location;

    @JsonProperty("ad_info")
    @Schema(description = "地址信息")
    private AdInfo adInfo;

    @Data
    public static class Location {

        @Schema(description = "纬度")
        private Double lat;

        @Schema(description = "经度")
        private Double lng;

    }

    @Data
    public static class AdInfo {

        @Schema(description = "国家")
        private String nation;

        @Schema(description = "国家代码")
        @JsonProperty("nation_code")
        private Integer nationCode;

        @Schema(description = "省份")
        private String province;

        @Schema(description = "城市")
        private String city;

        @Schema(description = "区县")
        private String district;

        @Schema(description = "邮编")
        private Integer adcode;
    }
}