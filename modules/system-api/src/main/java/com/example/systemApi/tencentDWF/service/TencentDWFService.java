package com.example.systemApi.tencentDWF.service;

import com.example.systemApi.tencentDWF.vo.TencentDWFWVo;
import com.example.systemApi.tencentDWF.vo.TencentDWResponse;
import com.example.systemApi.tencentDWF.vo.TencentDWVo;
import com.example.common.core.domain.R;

public interface TencentDWFService {


    /**
     * @description 获取IP定位信息
     * @author 黄家力
     * @date 2026/7/21 22:38
     * @return R<TencentDWVo>
     */
    R<TencentDWVo> getIpLocation();

    /**
     * @description 获取IP定位信息
     * @author 黄家力
     * @date 2026/7/21 22:38
     * @return R<TencentDWResponse>
     */
    R<TencentDWResponse> getLocationOriginal();

    /**
     * @description 获取IP定位信息
     * @author 黄家力
     * @date 2026/7/21 22:38
     * @return R<TencentDWFWVo>
     */
    R<TencentDWFWVo> getLocation();

    /**
     * @description 获取IP定位信息
     * @author 黄家力
     * @date 2026/7/21 22:38
     * @return R<TencentDWFWVo>
     */
    R<TencentDWFWVo> getLocationByMap();
}
