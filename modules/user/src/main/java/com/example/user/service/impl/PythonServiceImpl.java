package com.example.user.service.impl;

import com.example.user.pojo.dto.fastApi.addDto;
import com.example.user.pojo.vo.fastApi.EnvCheckVo;
import com.example.user.pojo.vo.fastApi.addVo;
import com.example.user.service.PythonService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Service
public class PythonServiceImpl implements PythonService {

    @Resource
    private WebClient webClient;

    @Resource
    private ObjectMapper objectMapper;

    private final String baseUrl = "http://localhost:8000";

    @Override
    public addVo add(double a, double b) {
        try {
            addDto request = new addDto();
            request.setA(a);
            request.setB(b);
            String responseBody = webClient.post()
                    .uri(baseUrl + "/add")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();  // 阻塞直到拿到结果
            return objectMapper.readValue(responseBody, addVo.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public EnvCheckVo check() {
        try {
            String responseBody = webClient.get()
                    .uri(baseUrl + "/health")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();  // 阻塞直到拿到结果
            if (responseBody != null) {
                return EnvCheckVo.success("FastAPI服务正常");
            } else {
                return EnvCheckVo.error("服务响应异常");
            }
        } catch (Exception e) {
            return EnvCheckVo.error("连接失败: " + e.getMessage());
        }
    }
}