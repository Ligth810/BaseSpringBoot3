package com.example.systemApi.service;

import com.example.systemApi.pojo.Vo.location.LocationFWVo;
import com.example.systemApi.pojo.Vo.location.LocationResponse;
import com.example.systemApi.pojo.Vo.location.LocationVo;
import com.example.common.core.domain.R;

public interface LocationService {


    /**
     * @description 获取IP定位信息
     * @author 黄家力
     * @date 2026/7/21 22:38
     * @return R<TencentDWVo>
     */
    R<LocationVo> getIpLocation();

    /**
     * @description 获取IP定位信息
     * @author 黄家力
     * @date 2026/7/21 22:38
     * @return R<TencentDWResponse>
     */
    R<LocationResponse> getLocationOriginal();

    /**
     * @description 获取IP定位信息
     * @author 黄家力
     * @date 2026/7/21 22:38
     * @return R<TencentDWFWVo>
     */
    R<LocationFWVo> getLocation();

    /**
     * @description 获取IP定位信息
     * @author 黄家力
     * @date 2026/7/21 22:38
     * @return R<TencentDWFWVo>
     */
    R<LocationFWVo> getLocationByMap();
}
