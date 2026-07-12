package com.example.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.auth.dto.PhoneLoginDto;
import com.example.auth.service.SmsLoginService;
import com.example.common.domain.R;
import com.example.common.enums.MsgEnum;
import com.example.common.redis.utils.RedisUtils;
import com.example.common.saToken.domain.LoginUserDo;
import com.example.common.utils.BeanCopyUtils;
import com.example.user.mapper.UserMapper;
import com.example.user.pojo.Do.UserDo;
import com.example.auth.utils.PhoneLoginUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;

@Slf4j
@Service
@Transactional
public class SmsLoginServiceImpl implements SmsLoginService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private PhoneLoginUtil phoneLoginUtil;

    // 统一使用相同的前缀风格
    private static final String PREFIX_VERIFICATION_CODE = "auth:verification:code:";      // 验证码存储
    private static final String PREFIX_VERIFICATION_CODE_FREQUENCY = "auth:verification:freq:"; // 频率限制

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
        // 检查用户是否被锁定
        String lockValue = RedisUtils.getCacheObject(lockKey);
        if (lockValue != null) {
            long expireTime = RedisUtils.getTimeToLive(lockKey);
            return R.fail("账号已被锁定，请在" + expireTime + "秒后重试");
        }

        // 从Redis获取验证码
        String key = PREFIX_VERIFICATION_CODE + dto.getPhone();
        String storedCode = RedisUtils.getCacheObject(key);
        if (storedCode == null) {
            return R.fail("验证码已过期");
        }
        if (!dto.getCode().equals(storedCode)) {
            // 验证码错误，处理失败计数
            return phoneLoginUtil.handlePhoneLoginFailed(dto.getPhone(), user);
        }
        // 验证成功后删除验证码
        RedisUtils.deleteObject(key);

        // 删除频率限制的key
        String frequencyKey = PREFIX_VERIFICATION_CODE_FREQUENCY + dto.getPhone();
        RedisUtils.deleteObject(frequencyKey);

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
