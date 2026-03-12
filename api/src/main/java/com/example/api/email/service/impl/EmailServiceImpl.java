package com.example.api.email.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.example.api.email.EmailDto.SendEmailCodeDto;
import com.example.api.email.service.EmailService;
import com.example.api.email.util.EmailTemplateUtil;
import com.example.common.domain.R;
import com.example.common.email.constant.EmailBusinessType;
import com.example.common.email.utils.MailUtils;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

@Service
public class EmailServiceImpl implements EmailService {

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    // Redis key 前缀
    private static final String REDIS_KEY_PREFIX = "email:code:";

    @Override
    public R<String> sendVerificationCode(SendEmailCodeDto dto) {
        String email = dto.getEmail();
        String businessType = StrUtil.isNotBlank(dto.getBusinessType()) ? dto.getBusinessType() : EmailBusinessType.DEFAULT;

        String frequencyKey  = buildFrequencyKey(email);
        Boolean hasFrequencyKey = redisTemplate.hasKey(frequencyKey);
        // 检查发送频率 - 如果需要保留，可以基于邮箱限制
        if (hasFrequencyKey != null && hasFrequencyKey) {
            return R.fail("发送过于频繁，请稍后再试");
        }
        // 生成验证码
        String code = RandomUtil.randomNumbers(6);
        // 构建邮件内容
        String emailContent = EmailTemplateUtil.buildEmailContent(code, businessType);
        String emailSubject = EmailTemplateUtil.buildEmailSubject(businessType);
        // 发送邮件
        String messageId = MailUtils.sendHtml(email, emailSubject, emailContent);
        if (StrUtil.isNotBlank(messageId)) {
            // 保存验证码到Redis
            String redisKey = buildKey(email);
            redisTemplate.opsForValue().set(redisKey, code, 5, TimeUnit.MINUTES);
            // 设置发送频率限制
            String lockKey = buildFrequencyKey(email);
            redisTemplate.opsForValue().set(lockKey, "1", 60, TimeUnit.SECONDS);
            return R.ok("验证码发送成功", messageId);
        } else {
            return R.fail("验证码发送失败");
        }
    }

    @Override
    public R<String> verifyCode(String email, String code, String businessType) {
        if (StrUtil.isBlank(email) || StrUtil.isBlank(code)) {
            return R.fail("邮箱或验证码不能为空");
        }
        String redisKey = buildKey(email);
        String storedCode = redisTemplate.opsForValue().get(redisKey);
        if (StrUtil.isBlank(storedCode)) {
            return R.fail("验证码已过期或不存在");
        }
        if (!code.equals(storedCode)) {
            return R.fail("验证码不正确");
        }
        // 验证成功后删除验证码（防止重复使用）
        redisTemplate.delete(redisKey);
        return R.ok("验证成功");
    }

    @Override
    public boolean checkCodeExists(String email, String businessType) {
        String redisKey = buildKey(email);
        String storedCode = redisTemplate.opsForValue().get(redisKey);
        return StrUtil.isNotBlank(storedCode);
    }

    // ==================== 私有方法 ====================

    /**
     * 构建Redis Key
     * @param email 邮箱
     * @return Redis key
     */
    private String buildKey(String email) {
        return REDIS_KEY_PREFIX + email;
    }

    /**
     * 构建频率限制的Redis Key
     * @param email 邮箱
     * @return Redis key
     */
    private String buildFrequencyKey(String email) {
        return REDIS_KEY_PREFIX + "lock:" + email;
    }
}