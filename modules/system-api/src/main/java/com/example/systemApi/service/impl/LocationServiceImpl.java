package com.example.systemApi.service.impl;

import com.example.common.core.config.properties.LocationProperties;
import com.example.common.core.enums.LocationMsgEnum;
import com.example.systemApi.service.LocationService;
import com.example.systemApi.vo.location.LocationFWVo;
import com.example.systemApi.vo.location.LocationResponse;
import com.example.systemApi.vo.location.LocationVo;
import com.example.common.core.domain.R;
import com.example.common.core.enums.LocationEnum;
import com.example.common.redis.utils.RedisUtils;
import com.example.common.satoken.domain.LoginUserDO;
import com.example.common.satoken.utils.LoginHelper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import java.time.Duration;

@Service
public class LocationServiceImpl implements LocationService {


    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private LocationProperties locationProperties;

    @Resource
    @Qualifier("locationWebClient")
    private WebClient locationWebClient;

    @Override
    public R<LocationVo> getIpLocation() {
        try {
            LoginUserDO loginUserDO = LoginHelper.getLoginUser();
            Long userId = loginUserDO.getId();
            LocationVo vo = RedisUtils.getCacheObject(LocationEnum.LOCATIONZDY.getKey() + userId);
            if (vo != null) {
                return R.ok(LocationMsgEnum.IPDW_OK.getMsg(), vo);
            } else {
                // 构建请求URL
                String url = UriComponentsBuilder.fromUriString(locationProperties.getUrl())
                        .queryParam("key", locationProperties.getKey())
                        .queryParam("output", "json")
                        .build()
                        .toUriString();

                // 发送请求并获取响应（同步阻塞）
                String responseBody = locationWebClient.get()
                        .uri(url)
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();  // 阻塞直到拿到结果

                // 解析响应
                JsonNode rootNode = objectMapper.readTree(responseBody);
                JsonNode resultNode = rootNode.path("result");
                LocationVo locationVo = objectMapper.treeToValue(resultNode, LocationVo.class);
                RedisUtils.setCacheObject(LocationEnum.LOCATIONZDY.getKey() + userId, locationVo, Duration.ofHours(1));
                return R.ok(LocationMsgEnum.IPDW_OK.getMsg(), locationVo);
            }
        } catch (Exception e) {
            return R.fail(LocationMsgEnum.IPDW_ERROR.getMsg(), e.getMessage());
        }
    }

    @Override
    public R<LocationResponse> getLocationOriginal() {
        try {
            LoginUserDO loginUserDO = LoginHelper.getLoginUser();
            Long userId = loginUserDO.getId();
            LocationResponse vo = RedisUtils.getCacheObject(LocationEnum.LOCATIONORIGINAL.getKey() + userId);
            if (vo != null) {
                return R.ok(LocationMsgEnum.IPDW_OK.getMsg(), vo);
            } else {
                // 构建请求URL
                String url = UriComponentsBuilder.fromUriString(locationProperties.getUrl())
                        .queryParam("key", locationProperties.getKey())
                        .queryParam("output", "json")
                        .build()
                        .toUriString();

                // 发送请求并获取响应（同步阻塞）
                LocationResponse responseBody = locationWebClient.get()
                        .uri(url)
                        .retrieve()
                        .bodyToMono(LocationResponse.class)
                        .block();  // 阻塞直到拿到结果
                RedisUtils.setCacheObject(LocationEnum.LOCATIONORIGINAL.getKey() + userId, responseBody, Duration.ofHours(1));
                return R.ok(LocationMsgEnum.IPDW_OK.getMsg(), responseBody);
            }
        } catch (Exception e) {
            return R.fail(LocationMsgEnum.IPDW_ERROR.getMsg(), e.getMessage());
        }
    }

    @Override
    public R<LocationFWVo> getLocation() {
        try {
            LoginUserDO loginUserDO = LoginHelper.getLoginUser();
            Long userId = loginUserDO.getId();
            LocationFWVo vo = RedisUtils.getCacheObject(LocationEnum.LOCATION.getKey() + userId);
            if (vo != null) {
                return R.ok(LocationMsgEnum.IPDW_OK.getMsg(), vo);
            } else {
                // 构建请求URL
                String url = UriComponentsBuilder.fromUriString(locationProperties.getUrl())
                        .queryParam("key", locationProperties.getKey())
                        .queryParam("output", "json")
                        .build()
                        .toUriString();

                // 获取响应
                String responseBody = locationWebClient.get()
                        .uri(url)
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();  // 阻塞直到拿到结果

                JsonNode rootNode = objectMapper.readTree(responseBody);
                JsonNode resultNode = rootNode.path("result");

                // 提取各节点
                String ipNode = resultNode.get("ip").asText();
                JsonNode adInfoNode = resultNode.path("ad_info");
                JsonNode locationNode = resultNode.path("location");

                // 方式1：先映射ad_info，再补充其他字段
                LocationFWVo adInfo = objectMapper.treeToValue(adInfoNode, LocationFWVo.class);
                adInfo.setIp(ipNode);
                adInfo.setLat(locationNode.path("lat").asDouble());
                adInfo.setLng(locationNode.path("lng").asDouble());
                RedisUtils.setCacheObject(LocationEnum.LOCATION.getKey() + userId, adInfo, Duration.ofHours(1));
                return R.ok(LocationMsgEnum.IPDW_OK.getMsg(), adInfo);
            }
        }
        catch (Exception e) {
            return R.fail(LocationMsgEnum.IPDW_ERROR.getMsg(), e.getMessage());
        }
    }
}
