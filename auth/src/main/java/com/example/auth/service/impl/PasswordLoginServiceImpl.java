package com.example.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.example.api.domain.bo.PushPayloadDTO;
import com.example.api.service.MessageService;
import com.example.auth.bo.PasswordLoginBo;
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
import com.example.auth.service.PasswordLoginService;
import com.example.auth.utils.PasswordLoginUtil;
import com.example.common.thread.utils.VirtualThreadUtils;
import com.example.user.entity.UserEntity;
import com.example.user.mapper.UserMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@Transactional
public class PasswordLoginServiceImpl implements PasswordLoginService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private MessageService messageService;

    @Resource(name = "scheduledExecutorService")
    private ScheduledExecutorService scheduledExecutorService;

    @Override
    public R<String> simpleLogin(String username, String password) {
        // 查询用户
        UserEntity user = userMapper.findByPropertyVoOne(UserEntity::getUsername,username,UserEntity.class);
        if (user == null) {
            return R.fail(MsgEnum.NOUSER_ERROR.getMsg());
        }
        // 检查是否禁用
        if (user.getDisable() != 0) {
            return R.fail(SystemEnums.ACCOUNT_EXCEPTION_ERROR.getMsg());
        }
        // 检查是否被踢下线
        String kickoutKey = KeysEnum.KICKOUT_KEY.getKey() + username;
        String kickoutValue = RedisUtils.getCacheObject(kickoutKey);
        if (kickoutValue != null) {
            long expireTime = RedisUtils.getTimeToLive(kickoutKey);
            return R.fail("账号已被踢下线，请在" + expireTime + "秒后重试");
        }
        // 检查是否被锁定
        String lockKey = KeysEnum.LOGIN_LOCK_KEY.getKey() + username;
        // 检查用户是否被锁定
        String lockValue = RedisUtils.getCacheObject(lockKey);
        if (lockValue != null) {
            long expireTime = RedisUtils.getTimeToLive(lockKey);
            return R.fail("账号已被锁定，请在" + expireTime + "秒后重试");
        }
        // 验证密码
        if (!BCrypt.checkpw(password, user.getPassword())) {
            return PasswordLoginUtil.handleFailedLogin(username);
        }
//        if (!password.equals(user.getPassword())) {
//            return PasswordLoginUtil.handleFailedLogin(username);
//        }
        // 密码正确，清除错误计数
        PasswordLoginUtil.clearLoginFailureCount(username);
        // 创建登录用户信息
        LoginUserDO loginUser = new LoginUserDO();
        BeanCopyUtils.copy(user, loginUser);
        loginUser.setLoginDeviceType(DeviceType.PC);
        // 登录成功，设置登录用户信息
        LoginHelper.loginByDevice(loginUser, DeviceType.PC);
        // 更新最后登录时间
        user.setLastLoginTime(DateUtils.getTime());
        userMapper.updateById(user);
        VirtualThreadUtils.virtualThreadExecutors().execute(() -> {
            String logStr = "[" + DateUtils.getTime() + "]" + loginUser.getUsername() + "通过账密登录系统";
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
        // 返回 Token 信息
        return R.ok(StpUtil.getTokenInfo());
    }

    @Override
    public R<String> passwordLogin(PasswordLoginBo bo) {
        // 查询用户
        UserEntity user = userMapper.findByPropertyVoOne(UserEntity::getUsername,bo.getUsername(),UserEntity.class);
        if(user == null){
            return R.fail(MsgEnum.NOUSER_ERROR.getMsg());
        }
        // 检查是否禁用
        Long disable = user.getDisable();
        if (disable != 0) {
            return R.fail(SystemEnums.ACCOUNT_EXCEPTION_ERROR.getMsg());
        }
        // 检查是否被踢下线
        String kickoutKey = KeysEnum.KICKOUT_KEY.getKey() + bo.getUsername();
        String kickoutValue = RedisUtils.getCacheObject(kickoutKey);
        if (kickoutValue != null) {
            long expireTime = RedisUtils.getTimeToLive(kickoutKey);
            return R.fail("账号已被踢下线，请在" + expireTime + "秒后重试");
        }
        // 检查用户是否被锁定
        String lockKey = KeysEnum.LOGIN_LOCK_KEY.getKey() + bo.getUsername();
        String lockValue = RedisUtils.getCacheObject(lockKey);
        if (lockValue != null) {
            long expireTime = RedisUtils.getTimeToLive(lockKey);
            return R.fail("账号已被锁定，请在" + expireTime + "秒后重试");
        }
        String storedCaptcha = RedisUtils.getCacheObject(KeysEnum.CAPTCHA.getKey() + bo.getCaptchaKey());
        if (storedCaptcha == null) {
            return R.fail(CaptchaEnums.EXPIRED.getMsg());
        }
        if (!bo.getCaptcha().equalsIgnoreCase(storedCaptcha)) {
            return R.fail(CaptchaEnums.ERROR.getMsg());
        }
        RedisUtils.deleteObject(KeysEnum.CAPTCHA.getKey() + bo.getCaptchaKey());
        // 验证密码
        if (!BCrypt.checkpw(bo.getPassword(), user.getPassword())) {
            return PasswordLoginUtil.handleFailedLogin(bo.getUsername());
        }
//        if (!bo.getPassword().equals(user.getPassword())) {
//            return PasswordLoginUtil.handleFailedLogin(bo.getUsername());
//        }
        // 创建登录用户信息
        LoginUserDO loginUser = new LoginUserDO();
        BeanCopyUtils.copy(user, loginUser);
        loginUser.setLoginDeviceType(DeviceType.PC);
        // 密码正确，清除错误计数
        PasswordLoginUtil.clearLoginFailureCount(bo.getUsername());
        LoginHelper.loginByDevice(loginUser, DeviceType.PC);
        // 更新最后登录时间
        user.setLastLoginTime(DateUtils.getTime());
        userMapper.updateById(user);
        VirtualThreadUtils.virtualThreadExecutors().execute(() -> {
            String logStr = "[" + DateUtils.getTime() + "]" + loginUser.getUsername() + "通过账密登录系统";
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
        return R.ok(StpUtil.getTokenInfo());    //  StpUtil.getTokenValue();//只返回token，不返回其他信息
    }
}