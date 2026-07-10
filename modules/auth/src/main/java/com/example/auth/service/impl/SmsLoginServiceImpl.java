package com.example.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.auth.dto.PhoneLoginDto;
import com.example.auth.service.SmsLoginService;
import com.example.common.domain.R;
import com.example.common.enums.MsgEnum;
import com.example.common.saToken.domain.LoginUserDo;
import com.example.common.sms.AliyunSmsHelper;
import com.example.common.utils.BeanCopyUtils;
import com.example.user.mapper.UserMapper;
import com.example.user.pojo.Do.UserDo;
import com.example.user.utils.PhoneLoginUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@Transactional
public class SmsLoginServiceImpl implements SmsLoginService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource(name = "scheduledExecutorService")  //开启虚拟线程时使用
    private ScheduledExecutorService scheduledExecutorService;

//    @Resource(name = "taskExecutor")  //开启普通线程时使用
//    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Resource
    private AliyunSmsHelper aliyunSmsHelper;

    @Resource
    private PhoneLoginUtil phoneLoginUtil;

    // 统一使用相同的前缀风格
    private static final String PREFIX_VERIFICATION_CODE = "auth:verification:code:";      // 验证码存储
    private static final String PREFIX_VERIFICATION_CODE_FREQUENCY = "auth:verification:freq:"; // 频率限制

    @Override
    public R<String> sendCode(String phone) {
        // 1. 检查是否频繁发送（1分钟内）
        String frequencyKey = PREFIX_VERIFICATION_CODE_FREQUENCY + phone; // 用于频率限制的key
        boolean isFrequent = Boolean.TRUE.equals(stringRedisTemplate.hasKey(frequencyKey));
        if (isFrequent) {
            // 获取剩余时间
            Long expireTime = stringRedisTemplate.getExpire(frequencyKey, TimeUnit.SECONDS);
            return R.fail("发送太频繁，请" + expireTime + "秒后再试");
        }

        // 2. 生成6位随机数字验证码
        String verificationCode = RandomUtil.randomNumbers(6);

        // 3. 删除该手机号之前的所有验证码记录
        String codeKey = PREFIX_VERIFICATION_CODE + phone;
        stringRedisTemplate.delete(codeKey);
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
//            stringRedisTemplate.opsForValue().set(codeKey, verificationCode, 3, TimeUnit.MINUTES);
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

            // 5. 发送成功，存储验证码（有效期3分钟）
            stringRedisTemplate.opsForValue().set(codeKey, verificationCode, 3, TimeUnit.MINUTES);

            // 6. 设置频率限制标记（有效期1分钟）
            stringRedisTemplate.opsForValue().set(frequencyKey, "1", 1, TimeUnit.MINUTES);
            log.info("短信发送成功，手机号: {}, 验证码: {}", phone, verificationCode);
        });
        return R.ok("验证码发送中");
    }

    @Override
    public R<String> login(PhoneLoginDto dto) {

        // 查询用户
        QueryWrapper<UserDo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", dto.getPhone());
        UserDo user = userMapper.selectOne(queryWrapper);
        if (user == null){
            return R.fail("该手机号尚未绑定账号");
        }

        // 检查账号是否被禁用
        Long disable = user.getDisable();
        if (disable != null && disable != 0) {
            return R.fail("您的账号存在异常，请联系管理员!");
        }

        // 先检查是否被锁定（使用手机号作为锁定key）
        String lockKey = "login:lock:" + dto.getPhone();
        ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();

        // 检查用户是否被锁定
        String lockValue = valueOperations.get(lockKey);
        if (lockValue != null) {
            Long expireTime = stringRedisTemplate.getExpire(lockKey, TimeUnit.SECONDS);
            return R.fail("账号已被锁定，请在" + expireTime + "秒后重试");
        }

        // 从Redis获取验证码
        String key = PREFIX_VERIFICATION_CODE + dto.getPhone();
        String storedCode = valueOperations.get(key);
        if (storedCode == null) {
            return R.fail("验证码已过期");
        }
        if (!dto.getCode().equals(storedCode)) {
            // 验证码错误，处理失败计数
            return phoneLoginUtil.handlePhoneLoginFailed(dto.getPhone(), user);
        }
        // 验证成功后删除验证码
        stringRedisTemplate.delete(key);

        // 删除频率限制的key
        String frequencyKey = PREFIX_VERIFICATION_CODE_FREQUENCY + dto.getPhone();
        stringRedisTemplate.delete(frequencyKey);

        // 验证码正确，清除错误计数
        phoneLoginUtil.clearPhoneLoginFailureCount(dto.getPhone());

        // 登录成功逻辑
        LoginUserDo loginUser = new LoginUserDo();
        BeanCopyUtils.copy(user, loginUser);
        StpUtil.login(user.getId());
        StpUtil.getTokenSession().set("user", loginUser);

        // 更新最后登录时间
        Date now = new Date();
        user.setLastLoginTime(now);
        userMapper.updateById(user);
        return R.ok(MsgEnum.LOGIN_SUCCESS.getMsg(), StpUtil.getTokenInfo());
    }
}
