package com.example.user.service.impl;

import com.example.user.pojo.dto.fastApi.addDto;
import com.example.user.pojo.vo.fastApi.EnvCheckVo;
import com.example.user.pojo.vo.fastApi.addVo;
import com.example.user.service.PythonService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Service
public class PythonServiceImpl implements PythonService {

    @Resource
    @Qualifier("pythonWebClient")
    private WebClient pythonWebClient;

    @Override
    public addVo add(double a, double b) {
        addDto request = new addDto();
        request.setA(a);
        request.setB(b);
        addVo responseBody = pythonWebClient.post()
                .uri("/add")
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
            String responseBody = pythonWebClient.get()
                    .uri("/health")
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