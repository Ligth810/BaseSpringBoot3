package com.example.systemApi.controller;

import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.log.enums.LogRateEnum;
import com.example.systemApi.service.LocationService;
import com.example.systemApi.vo.location.LocationFWVo;
import com.example.systemApi.vo.location.LocationResponse;
import com.example.systemApi.vo.location.LocationVo;
import com.example.common.core.domain.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tencentDWF")
@Tag(name = "腾讯定位接口")
public class LocationController {

    @Autowired
    private LocationService locationService;

    @GetMapping("/ip")
    @Operation(summary = "获取用户IP地址")
    @Log(title = "腾讯定位接口", businessType = BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<LocationVo> getIpLocation() {
        return locationService.getIpLocation();
    }

    @GetMapping("/ipOriginal")
    @Operation(summary = "获取用户IP地址(原始格式)")
    @Log(title = "腾讯定位接口", businessType = BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<LocationResponse> getIpLocationOriginal() {
        return locationService.getLocationOriginal();
    }

    @GetMapping("/ipdw")
    @Operation(summary = "获取用户IP地址(统一格式)")
    @Log(title = "腾讯定位接口", businessType = BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<LocationFWVo> getIpLocationFW() {
        return locationService.getLocation();
    }

    @GetMapping("/ipdwByMap")
    @Operation(summary = "获取用户IP地址(统一格式)(Map参数)")
    @Log(title = "腾讯定位接口", businessType = BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<LocationFWVo> getIpLocationFWByMap() {
        return locationService.getLocationByMap();
    }
}
