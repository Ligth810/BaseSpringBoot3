package com.example.systemApi.tencentDWF.service.impl;

import com.example.systemApi.tencentDWF.service.TencentDWFService;
import com.example.systemApi.tencentDWF.vo.TencentDWFWVo;
import com.example.systemApi.tencentDWF.vo.TencentDWResponse;
import com.example.systemApi.tencentDWF.vo.TencentDWVo;
import com.example.common.core.domain.R;
import com.example.common.core.enums.LocationEnum;
import com.example.common.redis.utils.RedisUtils;
import com.example.common.satoken.domain.LoginUserDO;
import com.example.common.satoken.utils.LoginHelper;
import com.example.common.tencent.TencentDWEnum;
import com.example.common.tencent.TencentDWProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import java.time.Duration;
import java.util.Map;

@Service
public class TencentDWFServiceImpl implements TencentDWFService {


    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private TencentDWProperties tencentDWProperties;

    @Resource
    @Qualifier("tencentDWWebClient")
    private WebClient tencentDWWebClient;

    @Override
    public R<TencentDWVo> getIpLocation() {
        try {
            LoginUserDO loginUserDO = LoginHelper.getLoginUser();
            String userId = loginUserDO.getId();
            TencentDWVo vo = RedisUtils.getCacheObject(LocationEnum.LOCATIONZDY.getKey() + userId);
            if (vo != null) {
                return R.ok(TencentDWEnum.IPDW_OK.getMsg(), vo);
            } else {
                // 构建请求URL
                String url = UriComponentsBuilder.fromUriString(tencentDWProperties.getUrl())
                        .queryParam("key", tencentDWProperties.getKey())
                        .queryParam("output", "json")
                        .build()
                        .toUriString();

                // 发送请求并获取响应（同步阻塞）
                String responseBody = tencentDWWebClient.get()
                        .uri(url)
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();  // 阻塞直到拿到结果

                // 解析响应
                JsonNode rootNode = objectMapper.readTree(responseBody);
                JsonNode resultNode = rootNode.path("result");
                TencentDWVo tencentDWVo = objectMapper.treeToValue(resultNode, TencentDWVo.class);
                RedisUtils.setCacheObject(LocationEnum.LOCATIONZDY.getKey() + userId, tencentDWVo, Duration.ofHours(1));
                return R.ok(TencentDWEnum.IPDW_OK.getMsg(), tencentDWVo);
            }
        } catch (Exception e) {
            return R.fail(TencentDWEnum.IPDW_ERROR.getMsg(), e.getMessage());
        }
    }

    @Override
    public R<TencentDWResponse> getLocationOriginal() {
        try {
            LoginUserDO loginUserDO = LoginHelper.getLoginUser();
            String userId = loginUserDO.getId();
            TencentDWResponse vo = RedisUtils.getCacheObject(LocationEnum.LOCATIONORIGINAL.getKey() + userId);
            if (vo != null) {
                return R.ok(TencentDWEnum.IPDW_OK.getMsg(), vo);
            } else {
                // 构建请求URL
                String url = UriComponentsBuilder.fromUriString(tencentDWProperties.getUrl())
                        .queryParam("key", tencentDWProperties.getKey())
                        .queryParam("output", "json")
                        .build()
                        .toUriString();

                // 发送请求并获取响应（同步阻塞）
                TencentDWResponse responseBody = tencentDWWebClient.get()
                        .uri(url)
                        .retrieve()
                        .bodyToMono(TencentDWResponse.class)
                        .block();  // 阻塞直到拿到结果
                RedisUtils.setCacheObject(LocationEnum.LOCATIONORIGINAL.getKey() + userId, responseBody, Duration.ofHours(1));
                return R.ok(TencentDWEnum.IPDW_OK.getMsg(), responseBody);
            }
        } catch (Exception e) {
            return R.fail(TencentDWEnum.IPDW_ERROR.getMsg(), e.getMessage());
        }
    }

    @Override
    public R<TencentDWFWVo> getLocation() {
        try {
            LoginUserDO loginUserDO = LoginHelper.getLoginUser();
            String userId = loginUserDO.getId();
            TencentDWFWVo vo = RedisUtils.getCacheObject(LocationEnum.LOCATION.getKey() + userId);
            if (vo != null) {
                return R.ok(TencentDWEnum.IPDW_OK.getMsg(), vo);
            } else {
                // 构建请求URL
                String url = UriComponentsBuilder.fromUriString(tencentDWProperties.getUrl())
                        .queryParam("key", tencentDWProperties.getKey())
                        .queryParam("output", "json")
                        .build()
                        .toUriString();

                // 获取响应
                String responseBody = tencentDWWebClient.get()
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
                TencentDWFWVo adInfo = objectMapper.treeToValue(adInfoNode, TencentDWFWVo.class);
                adInfo.setIp(ipNode);
                adInfo.setLat(locationNode.path("lat").asDouble());
                adInfo.setLng(locationNode.path("lng").asDouble());
                RedisUtils.setCacheObject(LocationEnum.LOCATION.getKey() + userId, adInfo, Duration.ofHours(1));
                return R.ok(TencentDWEnum.IPDW_OK.getMsg(), adInfo);
            }
        }
        catch (Exception e) {
            return R.fail(TencentDWEnum.IPDW_ERROR.getMsg(), e.getMessage());
        }
    }

    @Override
    public R<TencentDWFWVo> getLocationByMap() {
        LoginUserDO loginUserDO = LoginHelper.getLoginUser();
        String userId = loginUserDO.getId();
        TencentDWFWVo vo = RedisUtils.getCacheObject(LocationEnum.LOCATION.getKey() + userId);
        if (vo != null) {
            return R.ok(TencentDWEnum.IPDW_OK.getMsg(), vo);
        } else {
            // 构建请求URL
            String url = UriComponentsBuilder.fromUriString(tencentDWProperties.getUrl())
                    .queryParam("key", tencentDWProperties.getKey())
                    .queryParam("output", "json")
                    .build()
                    .toUriString();

            // 获取整个响应，使用Map接收
            Map responseBody = tencentDWWebClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();  // 阻塞直到拿到结果

            // 提取 result.ad_info
            Map<String, Object> result = (Map<String, Object>) responseBody.get("result");
            String ip = (String) result.get("ip");
            Map<String, Object> location = (Map<String, Object>) result.get("location");
            Map<String, Object> adInfoMap = (Map<String, Object>) result.get("ad_info");

            // 转换为AdInfo对象
            TencentDWFWVo adInfo = new TencentDWFWVo();
            adInfo.setIp(ip);
            adInfo.setLat((Double) location.get("lat"));
            adInfo.setLng((Double) location.get("lng"));
            adInfo.setNation((String) adInfoMap.get("nation"));
            adInfo.setNationCode((Integer) adInfoMap.get("nation_code"));
            adInfo.setProvince((String) adInfoMap.get("province"));
            adInfo.setCity((String) adInfoMap.get("city"));
            adInfo.setDistrict((String) adInfoMap.get("district"));
            adInfo.setAdcode((Integer) adInfoMap.get("adcode"));
            RedisUtils.setCacheObject(LocationEnum.LOCATION.getKey() + userId, adInfo, Duration.ofHours(1));
            return R.ok(TencentDWEnum.IPDW_OK.getMsg(), adInfo);
        }
    }
}
