package com.example.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.auth.dto.PasswordLoginDto;
import com.example.auth.service.PasswordLoginService;
import com.example.common.redis.utils.RedisUtils;
import com.example.user.mapper.UserMapper;
import com.example.user.pojo.Do.UserDo;
import com.example.auth.utils.PasswordLoginUtil;
import com.example.common.domain.R;
import com.example.common.enums.MsgEnum;
import com.example.common.saToken.domain.LoginUserDo;
import com.example.common.utils.BeanCopyUtils;
import jakarta.annotation.Resource;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.Date;

@Service
public class PasswordLoginServiceImpl implements PasswordLoginService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private PasswordLoginUtil passwordLoginUtil;

    @Override
    public R<String> simpleLogin(String username, String password) {

        // 检查是否被锁定
        String lockKey = "login:lock:" + username;

        // 检查用户是否被锁定
        String lockValue = RedisUtils.getCacheObject(lockKey);
        if (lockValue != null) {
            long expireTime = RedisUtils.getTimeToLive(lockKey);
            return R.fail("账号已被锁定，请在" + expireTime + "秒后重试");
        }
        // 1. 查询用户
        QueryWrapper<UserDo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        UserDo user = userMapper.selectOne(queryWrapper);
        
        if (user == null) {
            return R.fail(MsgEnum.NOUSER_ERROR.getMsg());
        }
        
        // 2. 检查是否禁用
        if (user.getDisable() != 0) {
            return R.fail("您的账号存在异常，请联系管理员!");
        }

        if (!BCrypt.checkpw(password, user.getPassword())) {
            return passwordLoginUtil.handleFailedLogin(username);
        }
        
        // 3. 验证密码
//        if (!password.equals(user.getPassword())) {
//            return passwordLoginUtil.handleFailedLogin(username);
//        }
        
        // 4. 登录成功，创建登录用户信息
        LoginUserDo loginUser = new LoginUserDo();
        BeanCopyUtils.copy(user, loginUser);
        
        // 5. Sa-Token 登录
        StpUtil.login(user.getId());
        
        // 6. 将用户信息存入 TokenSession
        StpUtil.getTokenSession().set("user", loginUser);
        
        // 7. 更新最后登录时间
        user.setLastLoginTime(new Date());
        userMapper.updateById(user);
        
        // 8. 返回 Token 信息
        return R.ok(MsgEnum.LOGIN_SUCCESS.getMsg(), StpUtil.getTokenInfo());
    }

    @Override
    public R<String> passwordLogin(PasswordLoginDto dto) {
        // 1. 先检查是否被锁定
        String lockKey = "login:lock:" + dto.getUsername();

        // 检查用户是否被锁定
        String lockValue = RedisUtils.getCacheObject(lockKey);
        if (lockValue != null) {
            Long expireTime = RedisUtils.getTimeToLive(lockKey);
            return R.fail("账号已被锁定，请在" + expireTime + "秒后重试");
        }

        // 2. 验证码验证
        if (!StringUtils.hasText(dto.getCaptcha()) || !StringUtils.hasText(dto.getCaptchaKey())) {
            return R.fail("请输入验证码");
        }

        String storedCaptcha = RedisUtils.getCacheObject("captcha:" + dto.getCaptchaKey());
        if (storedCaptcha == null) {
            return R.fail("验证码已过期");
        }
        if (!dto.getCaptcha().equalsIgnoreCase(storedCaptcha)) {
            return R.fail("验证码错误");
        }
        RedisUtils.deleteObject("captcha:" + dto.getCaptchaKey());

        // 3. 查询用户
        QueryWrapper<UserDo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", dto.getUsername());
        UserDo user = userMapper.selectOne(queryWrapper);
        LoginUserDo loginUser = new LoginUserDo();
        BeanCopyUtils.copy(user, loginUser);
        if(user == null){
            return R.fail(MsgEnum.NOUSER_ERROR.getMsg());
        }
        Long disable = user.getDisable();
        if (disable != 0) {
            return R.fail("您的账号存在异常，请联系管理员!");
        }
        // 4. 验证密码
        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            return passwordLoginUtil.handleFailedLogin(dto.getUsername());
        }
//        if (!dto.getPassword().equals(user.getPassword())) {
//            return passwordLoginUtil.handleFailedLogin(dto.getUsername());
//        }

        // 5. 密码正确，清除错误计数
        passwordLoginUtil.clearLoginFailureCount(dto.getUsername());

        // 6. 原有的登录成功逻辑
        StpUtil.login(user.getId());

        // 将token存入Redis
        StpUtil.getTokenSession().set("user", loginUser);
//        String token = StpUtil.getTokenValue();

        // 更新最后登录时间
        Date now = new Date();
        user.setLastLoginTime(now);
        userMapper.updateById(user);
        return R.ok(MsgEnum.LOGIN_SUCCESS.getMsg(), StpUtil.getTokenInfo());
    }
}