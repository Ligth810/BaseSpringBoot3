package com.example.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.example.api.domain.bo.PushPayloadDTO;
import com.example.api.service.MessageService;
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
import com.example.auth.bo.PhoneLoginBo;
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
    public R<String> login(PhoneLoginBo bo) {
        // 查询用户
        UserEntity user = userMapper.findByPropertyOne(UserEntity::getPhone, bo.getPhone());
        if (user == null){
            return R.fail(SystemEnums.PHONE_NOT_BIND_ERROR.getMsg());
        }
        // 检查账号是否被禁用
        Long disable = user.getDisable();
        if (disable != null && disable != 0) {
            return R.fail(SystemEnums.ACCOUNT_EXCEPTION_ERROR.getMsg());
        }
        // 检查是否被踢下线
        String kickoutKey = KeysEnum.KICKOUT_KEY.getKey() + user.getUsername();
        String kickoutValue = RedisUtils.getCacheObject(kickoutKey);
        if (kickoutValue != null) {
            long expireTime = RedisUtils.getTimeToLive(kickoutKey);
            return R.fail("账号已被踢下线，请在" + expireTime + "秒后重试");
        }
        // 检查用户是否被锁定（使用手机号作为锁定key）
        String lockKey = KeysEnum.LOGIN_LOCK_KEY.getKey() + bo.getPhone();
        String lockValue = RedisUtils.getCacheObject(lockKey);
        if (lockValue != null) {
            long expireTime = RedisUtils.getTimeToLive(lockKey);
            return R.fail("账号已被锁定，请在" + expireTime + "秒后重试");
        }
        // 从Redis获取验证码
        String key = KeysEnum.PREFIX_VERIFICATION_CODE.getKey() + bo.getPhone();
        String storedCode = RedisUtils.getCacheObject(key);
        if (storedCode == null) {
            return R.fail(CaptchaEnums.EXPIRED.getMsg());
        }
        if (!bo.getCode().equals(storedCode)) {
            // 验证码错误，处理失败计数
            return PhoneLoginUtil.handlePhoneLoginFailed(bo.getPhone());
        }
        // 验证成功后删除验证码
        RedisUtils.deleteObject(key);
        // 删除频率限制的key
        String frequencyKey = KeysEnum.PREFIX_VERIFICATION_CODE_FREQUENCY.getKey() + bo.getPhone();
        RedisUtils.deleteObject(frequencyKey);
        // 验证码正确，清除错误计数
        PhoneLoginUtil.clearPhoneLoginFailureCount(bo.getPhone());
        // 登录成功逻辑
        LoginUserDO loginUser = new LoginUserDO();
        BeanCopyUtils.copy(user, loginUser);
        loginUser.setLoginDeviceType(DeviceType.PC);
        LoginHelper.loginByDevice(loginUser, DeviceType.PC);
        // 更新最后登录时间
        user.setLastLoginTime(DateUtils.getTime());
        userMapper.updateById(user);
        VirtualThreadUtils.virtualThreadExecutors().execute(() -> {
            String logStr = "[" + DateUtils.getTime() + "]" + loginUser.getUsername() + "通过手机号登录系统";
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
        }, 3, TimeUnit.SECONDS);
        return R.ok(StpUtil.getTokenInfo());
    }
}
