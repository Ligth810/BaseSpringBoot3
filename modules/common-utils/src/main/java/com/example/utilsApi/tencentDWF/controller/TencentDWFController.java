package com.example.utilsApi.tencentDWF.controller;

import com.example.utilsApi.tencentDWF.service.TencentDWFService;
import com.example.utilsApi.tencentDWF.vo.TencentDWFWVo;
import com.example.utilsApi.tencentDWF.vo.TencentDWResponse;
import com.example.utilsApi.tencentDWF.vo.TencentDWVo;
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
public class TencentDWFController {

    @Autowired
    private TencentDWFService tencentDWFService;

    @GetMapping("/ip")
    @Operation(summary = "获取用户IP地址")
    public R<TencentDWVo> getIpLocation() {
        return tencentDWFService.getIpLocation();
    }

    @GetMapping("/ipOriginal")
    @Operation(summary = "获取用户IP地址(原始格式)")
    public R<TencentDWResponse> getIpLocationOriginal() {
        return tencentDWFService.getLocationOriginal();
    }

    @GetMapping("/ipdw")
    @Operation(summary = "获取用户IP地址(统一格式)")
    public R<TencentDWFWVo> getIpLocationFW() {
        return tencentDWFService.getLocation();
    }

    @GetMapping("/ipdwByMap")
    @Operation(summary = "获取用户IP地址(统一格式)(Map参数)")
    public R<TencentDWFWVo> getIpLocationFWByMap() {
        return tencentDWFService.getLocationByMap();
    }
}
