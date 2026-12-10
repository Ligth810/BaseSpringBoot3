package com.example.systemApi.controller;

import com.example.common.core.domain.R;
import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.log.enums.LogRateEnum;
import com.example.common.ratelimiter.annotation.RateLimiter;
import com.example.common.ratelimiter.enums.LimitType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * 测试分布式限流样例
 */
@Slf4j
@RestController
@RequestMapping("/demo/rateLimiter")
@Tag(name = "Redis分布式限流样例")
public class RedisRateLimiterController {

    /**
     * 测试全局限流
     * 全局影响
     */
    @RateLimiter(count = 2, time = 10)
    @GetMapping("/test")
    @Operation(summary = "测试全局限流")
    @Log(title = "Redis分布式限流样例", businessType = BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<String> test(String value) {
        return R.ok(value);
    }

    /**
     * 测试请求IP限流
     * 同一IP请求受影响
     */
    @RateLimiter(count = 2, time = 10, limitType = LimitType.IP)
    @GetMapping("/testip")
    @Operation(summary = "测试请求IP限流")
    @Log(title = "Redis分布式限流样例", businessType = BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<String> testip(String value) {
        return R.ok(value);
    }

    /**
     * 测试集群实例限流
     * 启动两个后端服务互不影响
     */
    @RateLimiter(count = 2, time = 10, limitType = LimitType.CLUSTER)
    @GetMapping("/testcluster")
    @Operation(summary = "测试集群实例限流")
    @Log(title = "Redis分布式限流样例", businessType = BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<String> testcluster(String value) {
        return R.ok(value);
    }

    /**
     * 测试请求IP限流(key基于参数获取)
     * 同一IP请求受影响
     * <p>
     * 简单变量获取 #变量 复杂表达式 #{#变量 != 1 ? 1 : 0}
     */
    @RateLimiter(count = 2, time = 10, limitType = LimitType.IP, key = "#value")
    @GetMapping("/testObj")
    @Operation(summary = "测试请求IP限流(key基于参数获取)")
    @Log(title = "Redis分布式限流样例", businessType = BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<String> testObj(String value) {
        return R.ok(value);
    }

}
