package com.example.api.sms.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.example.api.sms.service.SmsService;
import com.example.common.domain.R;
import com.example.common.file.Constants;
import com.example.common.redis.utils.RedisUtils;
import com.example.common.sms.AliyunSmsHelper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.concurrent.ScheduledExecutorService;

@Slf4j
@Service
public class SmsServiceImpl implements SmsService {

    @Resource(name = "scheduledExecutorService")  //开启虚拟线程时使用
    private ScheduledExecutorService scheduledExecutorService;

//    @Resource(name = "taskExecutor")  //开启普通线程时使用
//    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Resource
    private AliyunSmsHelper aliyunSmsHelper;

    // 统一使用相同的前缀风格
    private static final String PREFIX_VERIFICATION_CODE = "auth:verification:code:";      // 验证码存储
    private static final String PREFIX_VERIFICATION_CODE_FREQUENCY = "auth:verification:freq:"; // 频率限制

    @Override
    public R<String> sendCode(String phone) {
        // 1. 检查是否频繁发送（1分钟内）
        String frequencyKey = PREFIX_VERIFICATION_CODE_FREQUENCY + phone; // 用于频率限制的key
        boolean isFrequent = RedisUtils.hasKey(frequencyKey);
        if (isFrequent) {
            // 获取剩余时间
            Long expireTime = RedisUtils.getTimeToLive(frequencyKey);
            return R.fail("发送太频繁，请" + expireTime + "秒后再试");
        }

        // 2. 生成6位随机数字验证码
        String verificationCode = RandomUtil.randomNumbers(6);

        // 3. 删除该手机号之前的所有验证码记录
        String codeKey = PREFIX_VERIFICATION_CODE + phone;
        RedisUtils.deleteObject(codeKey);
//        try {
//            // 4. 同步发送短信
//            String signName = "速通互联验证码";
//            String templateCode = "100001";
//            String templateParam = String.format("{\"code\":\"%s\",\"min\":\"3\"}", verificationCode);
//
//            // 调用短信接口，这里假设sendMessage返回boolean或抛出异常
//            aliyunSmsHelper.sendMessage(signName, templateCode, phone, templateParam);
//
//            // 5. 发送成功存Redis
//            RedisUtils.setCacheObject(codeKey, verificationCode, Duration.ofMinutes(Constants.CAPTCHA_EXPIRATION));
//
//            // 6. 设置频率限制标记（有效期1分钟）
//            RedisUtils.setCacheObject(frequencyKey, "1", Duration.ofMinutes(Constants.CAPTCHA_SMSSENDINTERVAL));
//            log.info("短信发送成功，手机号: {}, 验证码: {}", phone, verificationCode);
//            return R.ok("验证码发送成功");
//        } catch (Exception e) {
//            return R.checkFail("短信发送失败，请稍后重试");
//        }
        // 4. 异步发送短信
        scheduledExecutorService.submit(() -> {
            String signName = "速通互联验证码";
            String templateCode = "100001";
            String templateParam = String.format("{\"code\":\"%s\",\"min\":\"3\"}", verificationCode);

            // 调用短信接口
            aliyunSmsHelper.sendMessage(signName, templateCode, phone, templateParam);

            // 5. 发送成功，存储验证码（有效期2分钟）
            RedisUtils.setCacheObject(codeKey, verificationCode, Duration.ofMinutes(Constants.CAPTCHA_EXPIRATION));

            // 6. 设置频率限制标记（有效期1分钟）
            RedisUtils.setCacheObject(frequencyKey, "1", Duration.ofMinutes(Constants.CAPTCHA_SMSSENDINTERVAL));
            log.info("短信发送成功，手机号: {}, 验证码: {}", phone, verificationCode);
        });
        return R.ok("验证码发送中");
    }
}
