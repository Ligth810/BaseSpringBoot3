package com.example.systemApi.controller.location;

import com.example.systemApi.service.LocationService;
import com.example.systemApi.pojo.Vo.location.LocationFWVo;
import com.example.systemApi.pojo.Vo.location.LocationResponse;
import com.example.systemApi.pojo.Vo.location.LocationVo;
import com.example.common.core.domain.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tencentDWF")
@Tag(name = "腾讯定位接口", description = "腾讯定位接口")
public class LocationController {

    @Autowired
    private LocationService locationService;

    @GetMapping("/ip")
    @Operation(summary = "获取用户IP地址")
    public R<LocationVo> getIpLocation() {
        return locationService.getIpLocation();
    }

    @GetMapping("/ipOriginal")
    @Operation(summary = "获取用户IP地址(原始格式)")
    public R<LocationResponse> getIpLocationOriginal() {
        return locationService.getLocationOriginal();
    }

    @GetMapping("/ipdw")
    @Operation(summary = "获取用户IP地址(统一格式)")
    public R<LocationFWVo> getIpLocationFW() {
        return locationService.getLocation();
    }

    @GetMapping("/ipdwByMap")
    @Operation(summary = "获取用户IP地址(统一格式)(Map参数)")
    public R<LocationFWVo> getIpLocationFWByMap() {
        return locationService.getLocationByMap();
    }
}
