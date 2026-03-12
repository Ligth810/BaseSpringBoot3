package com.example.api.sms.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.example.api.sms.service.SmsService;
import com.example.common.domain.R;
import com.example.common.sms.AliyunSmsHelper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class SmsServiceImpl implements SmsService {

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Resource(name = "taskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Resource
    private AliyunSmsHelper aliyunSmsHelper;

    @Override
    public R<String> sendCode(String phone) {
        // 1. 检查是否频繁发送
        String key = "auth:verification:" + phone;
        boolean isSent = Boolean.TRUE.equals(redisTemplate.hasKey(key));
        if (isSent) {
            // 若之前发送的验证码未过期，则提示发送频繁
            return R.checkFail("验证码已发送，请稍后再试");
        }
        // 2. 生成6位随机数字验证码
        String verificationCode = RandomUtil.randomNumbers(6);

//        try {
//            // 3. 同步发送短信
//            String signName = "速通互联验证码";
//            String templateCode = "100001";
//            String templateParam = String.format("{\"code\":\"%s\",\"min\":\"3\"}", verificationCode);
//
//            // 调用短信接口，这里假设sendMessage返回boolean或抛出异常
//            aliyunSmsHelper.sendMessage(signName, templateCode, phone, templateParam);
//
//            // 4. 发送成功存Redis
//            redisTemplate.opsForValue().set(key, verificationCode, 3, TimeUnit.MINUTES);
//            return R.ok("验证码发送成功");
//        } catch (Exception e) {
//            return R.checkFail("短信发送失败，请稍后重试");
//        }
        // 3. 异步发送短信
        threadPoolTaskExecutor.submit(() -> {
            String signName = "速通互联验证码";
            String templateCode = "100001";
            String templateParam = String.format("{\"code\":\"%s\",\"min\":\"3\"}", verificationCode);
            aliyunSmsHelper.sendMessage(signName, templateCode, phone, templateParam);
            // 发送成功，更新状态
            redisTemplate.opsForValue().set(key, verificationCode, 3, TimeUnit.MINUTES);
            log.info("短信发送成功，手机号: {}", phone);
        });
        return R.ok("验证码发送中");
    }
}
