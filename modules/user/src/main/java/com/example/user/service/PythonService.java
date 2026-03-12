package com.example.user.service;

import com.example.user.pojo.dto.fastApi.addDto;
import com.example.user.pojo.vo.fastApi.EnvCheckVo;
import com.example.user.pojo.vo.fastApi.addVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
public class PythonService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String baseUrl = "http://localhost:8000";

    public addVo add(double a, double b) {
        addDto request = new addDto();
        request.setA(a);
        request.setB(b);
        ResponseEntity<addVo> response = restTemplate.postForEntity(baseUrl + "/add", request, addVo.class);
        return response.getBody();
    }

    public EnvCheckVo check() {
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(baseUrl + "/health", String.class);
            if (response.getStatusCode().is2xxSuccessful()) {
                return EnvCheckVo.success("FastAPI服务正常");
            } else {
                return EnvCheckVo.error("服务响应异常");
            }
        } catch (Exception e) {
            return EnvCheckVo.error("连接失败: " + e.getMessage());
        }
    }
}