package com.example.api.tencentDWF.service.impl;

import com.example.api.tencentDWF.service.TencentDWFService;
import com.example.api.tencentDWF.vo.TencentDWFWVo;
import com.example.api.tencentDWF.vo.TencentDWVo;
import com.example.common.domain.R;
import com.example.common.tencentDW.TencentDWEnum;
import com.example.common.tencentDW.TencentDWProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class TencentDWFServiceImpl implements TencentDWFService {


    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private TencentDWProperties tencentDWProperties;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public R<TencentDWVo> getIpLocation() {
        try {
            // 构建请求URL
            String url = UriComponentsBuilder.fromUriString(tencentDWProperties.getUrl())
                    .queryParam("key", tencentDWProperties.getKey())
                    .queryParam("output", "json")
                    .build()
                    .toUriString();

            // 获取响应
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            // 直接解析为JsonNode，提取result
            JsonNode rootNode = objectMapper.readTree(response.getBody());
            JsonNode resultNode = rootNode.path("result");

            // 将result节点转换为AdInfo对象
            return R.ok(TencentDWEnum.IPDW_OK.getMsg(), objectMapper.treeToValue(resultNode, TencentDWVo.class));
        } catch (Exception e) {
            return R.fail(TencentDWEnum.IPDW_ERROR.getMsg(), e.getMessage());
        }
    }

    @Override
    public R<TencentDWFWVo> getLocation() {
        try {
            // 构建请求URL
            String url = UriComponentsBuilder.fromHttpUrl(tencentDWProperties.getUrl())
                    .queryParam("key", tencentDWProperties.getKey())
                    .queryParam("output", "json")
                    .build()
                    .toUriString();

            // 获取响应
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            JsonNode rootNode = objectMapper.readTree(response.getBody());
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
            return R.ok(TencentDWEnum.IPDW_OK.getMsg(), adInfo);
        }
        catch (Exception e) {
            return R.fail(TencentDWEnum.IPDW_ERROR.getMsg(), e.getMessage());
        }
    }

//    @Override
//    public R<TencentDWFWVo> getLocation() {
//        // 构建请求URL
//        String url = UriComponentsBuilder.fromUriString(tencentDWProperties.getUrl())
//                .queryParam("key", tencentDWProperties.getKey())
//                .queryParam("output", "json")
//                .build()
//                .toUriString();
//
//        // 获取整个响应，使用Map接收
//        Map<String, Object> response = restTemplate.getForObject(url, Map.class);
//
//        // 提取 result.ad_info
//        Map<String, Object> result = (Map<String, Object>) response.get("result");
//        String ip = (String) result.get("ip");
//        Map<String, Object> location = (Map<String, Object>) result.get("location");
//        Map<String, Object> adInfoMap = (Map<String, Object>) result.get("ad_info");
//
//        // 转换为AdInfo对象
//        TencentDWFWVo adInfo = new TencentDWFWVo();
//        adInfo.setIp(ip);
//        adInfo.setLat((Double) location.get("lat"));
//        adInfo.setLng((Double) location.get("lng"));
//        adInfo.setNation((String) adInfoMap.get("nation"));
//        adInfo.setNationCode((Integer) adInfoMap.get("nation_code"));
//        adInfo.setProvince((String) adInfoMap.get("province"));
//        adInfo.setCity((String) adInfoMap.get("city"));
//        adInfo.setDistrict((String) adInfoMap.get("district"));
//        adInfo.setAdcode((Integer) adInfoMap.get("adcode"));
//        return R.ok(TencentDWEnum.IPDW_OK.getMsg(), adInfo);
//    }
}
