package com.example.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.example.api.log.domain.dto.PushPayloadDTO;
import com.example.api.message.service.MessageService;
import com.example.common.core.domain.R;
import com.example.common.core.enums.*;
import com.example.common.core.utils.DateUtils;
import com.example.common.log.enums.LogRateEnum;
import com.example.common.log.enums.LogTypeEnum;
import com.example.common.log.util.LogUtil;
import com.example.common.redis.utils.RedisUtils;
import com.example.common.satoken.domain.LoginUserDO;
import com.example.common.satoken.utils.LoginHelper;
import com.example.common.core.utils.BeanCopyUtils;
import com.example.auth.service.SmsLoginService;
import com.example.auth.utils.PhoneLoginUtil;
import com.example.common.thread.utils.VirtualThreadUtils;
import com.example.user.entity.UserEntity;
import com.example.user.mapper.UserMapper;
import com.example.auth.dto.PhoneLoginDto;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@Transactional
public class SmsLoginServiceImpl implements SmsLoginService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private MessageService messageService;

    @Resource(name = "scheduledExecutorService")
    private ScheduledExecutorService scheduledExecutorService;

    @Override
    public R<String> login(PhoneLoginDto dto) {

        // 先检查是否被锁定（使用手机号作为锁定key）
        String lockKey = KeysEnum.LOGIN_LOCK_KEY.getKey() + dto.getPhone();
        // 检查用户是否被锁定
        String lockValue = RedisUtils.getCacheObject(lockKey);
        if (lockValue != null) {
            long expireTime = RedisUtils.getTimeToLive(lockKey);
            return R.fail("账号已被锁定，请在" + expireTime + "秒后重试");
        }
        // 查询用户
        UserEntity user = userMapper.findByPropertyOne(UserEntity::getPhone, dto.getPhone());
        if (user == null){
            return R.fail(SystemEnums.PHONE_NOT_BIND_ERROR.getMsg());
        }
        // 检查账号是否被禁用
        Long disable = user.getDisable();
        if (disable != null && disable != 0) {
            return R.fail(SystemEnums.ACCOUNT_EXCEPTION_ERROR.getMsg());
        }
        // 从Redis获取验证码
        String key = KeysEnum.PREFIX_VERIFICATION_CODE.getKey() + dto.getPhone();
        String storedCode = RedisUtils.getCacheObject(key);
        if (storedCode == null) {
            return R.fail(CaptchaEnums.EXPIRED.getMsg());
        }
        if (!dto.getCode().equals(storedCode)) {
            // 验证码错误，处理失败计数
            return PhoneLoginUtil.handlePhoneLoginFailed(dto.getPhone());
        }
        // 验证成功后删除验证码
        RedisUtils.deleteObject(key);
        // 删除频率限制的key
        String frequencyKey = KeysEnum.PREFIX_VERIFICATION_CODE_FREQUENCY.getKey() + dto.getPhone();
        RedisUtils.deleteObject(frequencyKey);
        // 验证码正确，清除错误计数
        PhoneLoginUtil.clearPhoneLoginFailureCount(dto.getPhone());
        // 登录成功逻辑
        LoginUserDO loginUser = new LoginUserDO();
        BeanCopyUtils.copy(user, loginUser);
        loginUser.setLoginDeviceType(DeviceType.PC);
        LoginHelper.loginByDevice(loginUser, DeviceType.PC);
        // 更新最后登录时间
        Date now = new Date();
        user.setLastLoginTime(now);
        userMapper.updateById(user);
        VirtualThreadUtils.virtualThreadExecutors().execute(() -> {
            String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + loginUser.getUsername() + "通过手机号登录系统";
            LogUtil.eventLog(loginUser, LogTypeEnum.LOGIN.getType(), logStr, LogRateEnum.INFO.getRate());
        });
        scheduledExecutorService.schedule(() -> {
            messageService.publishMessage(
                    List.of(user.getId()),
                    PushPayloadDTO.of(
                            PushTypeEnum.MESSAGE,
                            PushSourceEnum.BACKEND,
                            user.getName()+MsgEnum.LOGIN_SUCCESS_MSG.getMsg(),
                            null
                    )
            );
            log.info("用户 {} 成功登录系统", user.getName());
        }, 5, TimeUnit.SECONDS);
        return R.ok(StpUtil.getTokenInfo());
    }
}
