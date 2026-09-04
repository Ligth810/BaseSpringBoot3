package com.example.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.example.auth.dto.PasswordLoginDto;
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
import com.example.user.mapper.UserMapper;
import com.example.user.pojo.Do.UserDo;
import jakarta.annotation.Resource;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;

@Service
@Transactional
public class PasswordLoginServiceImpl implements PasswordLoginService {

    @Resource
    private UserMapper userMapper;

    @Override
    public R<String> simpleLogin(String username, String password) {

        // 检查是否被锁定
        String lockKey = KeysEnum.LOGIN_LOCK_KEY.getKey() + username;
        // 检查用户是否被锁定
        String lockValue = RedisUtils.getCacheObject(lockKey);
        if (lockValue != null) {
            long expireTime = RedisUtils.getTimeToLive(lockKey);
            return R.fail("账号已被锁定，请在" + expireTime + "秒后重试");
        }
        // 查询用户
        UserDo user = userMapper.findByPropertyVoOne(UserDo::getUsername,username,UserDo.class);
        if (user == null) {
            return R.fail(MsgEnum.NOUSER_ERROR.getMsg());
        }
        // 检查是否禁用
        if (user.getDisable() != 0) {
            return R.fail(SystemEnums.ACCOUNT_EXCEPTION_ERROR.getMsg());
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
        user.setLastLoginTime(new Date());
        userMapper.updateById(user);
        VirtualThreadUtils.virtualThreadExecutors().execute(() -> {
            String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + loginUser.getUsername() + "通过账密登录系统";
            LogUtil.eventLog(loginUser, LogTypeEnum.LOGIN.getType(), logStr, LogRateEnum.INFO.getRate());
        });
        // 返回 Token 信息
        return R.ok(MsgEnum.LOGIN_SUCCESS.getMsg(), StpUtil.getTokenInfo());
    }

    @Override
    public R<String> passwordLogin(PasswordLoginDto dto) {

        // 先检查是否被锁定
        String lockKey = KeysEnum.LOGIN_LOCK_KEY.getKey() + dto.getUsername();
        // 检查用户是否被锁定
        String lockValue = RedisUtils.getCacheObject(lockKey);
        if (lockValue != null) {
            long expireTime = RedisUtils.getTimeToLive(lockKey);
            return R.fail("账号已被锁定，请在" + expireTime + "秒后重试");
        }
        String storedCaptcha = RedisUtils.getCacheObject(KeysEnum.CAPTCHA.getKey() + dto.getCaptchaKey());
        if (storedCaptcha == null) {
            return R.fail(CaptchaEnums.EXPIRED.getMsg());
        }
        if (!dto.getCaptcha().equalsIgnoreCase(storedCaptcha)) {
            return R.fail(CaptchaEnums.ERROR.getMsg());
        }
        RedisUtils.deleteObject(KeysEnum.CAPTCHA.getKey() + dto.getCaptchaKey());
        // 查询用户
        UserDo user = userMapper.findByPropertyVoOne(UserDo::getUsername,dto.getUsername(),UserDo.class);
        if(user == null){
            return R.fail(MsgEnum.NOUSER_ERROR.getMsg());
        }
        Long disable = user.getDisable();
        if (disable != 0) {
            return R.fail(SystemEnums.ACCOUNT_EXCEPTION_ERROR.getMsg());
        }
        // 验证密码
        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            return PasswordLoginUtil.handleFailedLogin(dto.getUsername());
        }
//        if (!dto.getPassword().equals(user.getPassword())) {
//            return PasswordLoginUtil.handleFailedLogin(dto.getUsername());
//        }
        // 创建登录用户信息
        LoginUserDO loginUser = new LoginUserDO();
        BeanCopyUtils.copy(user, loginUser);
        loginUser.setLoginDeviceType(DeviceType.PC);
        // 密码正确，清除错误计数
        PasswordLoginUtil.clearLoginFailureCount(dto.getUsername());
        LoginHelper.loginByDevice(loginUser, DeviceType.PC);
        // 更新最后登录时间
        user.setLastLoginTime(new Date());
        userMapper.updateById(user);
        VirtualThreadUtils.virtualThreadExecutors().execute(() -> {
            String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + loginUser.getUsername() + "通过账密登录系统";
            LogUtil.eventLog(loginUser, LogTypeEnum.LOGIN.getType(), logStr, LogRateEnum.INFO.getRate());
        });
        return R.ok(MsgEnum.LOGIN_SUCCESS.getMsg(), StpUtil.getTokenInfo());    //  StpUtil.getTokenValue();
    }
}