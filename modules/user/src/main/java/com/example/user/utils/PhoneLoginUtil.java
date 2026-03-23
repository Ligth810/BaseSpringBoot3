package com.example.user.utils;

import com.example.common.domain.R;
import com.example.user.pojo.Do.UserDo;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;

@Component
public class PhoneLoginUtil {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 处理手机号登录失败
     */
    public R<String> handlePhoneLoginFailed(String phone, UserDo user) {
        String failKey = "login:fail:phone:" + phone;
        ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();

        // 获取当前失败次数
        String failCountStr = valueOperations.get(failKey);
        int failCount = failCountStr == null ? 0 : Integer.parseInt(failCountStr);

        // 失败次数加1
        failCount++;
        valueOperations.set(failKey, String.valueOf(failCount), 24, TimeUnit.HOURS);

        // 如果失败次数达到5次，锁定账号
        if (failCount >= 5) {
            String lockKey = "login:lock:" + phone;
            // 锁定15分钟
            valueOperations.set(lockKey, "locked", 15, TimeUnit.MINUTES);
            return R.fail("验证码错误次数过多，账号已被锁定15分钟");
        }

        // 返回剩余尝试次数
        int remainingAttempts = 5 - failCount;
        String errorMsg = "验证码错误或手机号未注册";
        if (remainingAttempts > 0) {
            errorMsg += "，剩余尝试次数：" + remainingAttempts + "次";
        }
        return R.fail(errorMsg);
    }

    /**
     * 清除手机号登录失败计数
     */
    public void clearPhoneLoginFailureCount(String phone) {
        String failKey = "login:fail:phone:" + phone;
        stringRedisTemplate.delete(failKey);
        // 同时清除锁定状态（如果存在）
        String lockKey = "login:lock:" + phone;
        stringRedisTemplate.delete(lockKey);
    }
}
