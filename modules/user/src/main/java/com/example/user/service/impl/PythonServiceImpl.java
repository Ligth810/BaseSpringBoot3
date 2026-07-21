package com.example.user.service.impl;

import com.example.user.pojo.dto.fastApi.addDto;
import com.example.user.pojo.vo.fastApi.EnvCheckVo;
import com.example.user.pojo.vo.fastApi.addVo;
import com.example.user.service.PythonService;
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

    private final String baseUrl = "http://localhost:8000";

    @Override
    public addVo add(double a, double b) {
        addDto request = new addDto();
        request.setA(a);
        request.setB(b);
        addVo responseBody = webClient.post()
                .uri(baseUrl + "/add")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(addVo.class)
                .block();  // 阻塞直到拿到结果
        return responseBody;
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