package com.example.user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.utils.DateUtils;
import com.example.common.log.enums.LogRateEnum;
import com.example.common.log.enums.LogTypeEnum;
import com.example.common.log.util.LogUtil;
import com.example.common.redis.bloomFilter.BloomFilterEnums;
import com.example.common.core.domain.R;
import com.example.common.core.enums.FormatsType;
import com.example.common.core.enums.KeysEnum;
import com.example.common.core.enums.MsgEnum;
import com.example.common.core.enums.SystemEnums;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.common.redis.utils.RedisUtils;
import com.example.common.satoken.domain.LoginUserDO;
import com.example.common.satoken.utils.LoginHelper;
import com.example.common.core.utils.BeanCopyUtils;
import com.example.common.thread.utils.VirtualThreadUtils;
import com.example.user.entity.UserEntity;
import com.example.user.mapper.UserMapper;
import com.example.user.mapper.UserTypeMapper;
import com.example.user.entity.UserTypeEntity;
import com.example.user.bo.user.SelectUserListBo;
import com.example.user.bo.user.UpdateInfoBo;
import com.example.user.bo.user.UserRegisterBo;
import com.example.user.vo.user.GetUserByIdVo;
import com.example.user.service.UserService;
import jakarta.annotation.Resource;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.apache.rocketmq.spring.support.RocketMQHeaders;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private UserTypeMapper userTypeMapper;

    @Override
    public R<String> register(UserRegisterBo dto) {
        // 验证密码是否一致
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            return R.fail("两次输入的密码不一致");
        }
        // 检查用户名是否已存在
        UserEntity user = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, dto.getUsername()));
        if (user != null) {
            return R.fail("用户名已存在");
        }
        ReentrantLock lock = new ReentrantLock(); //传入true表示公平锁
        lock.lock();
        try {
            lock.lock();  // ReentrantLock 重入锁
            Long userTypeDm = 1L;
            UserTypeEntity userType= userTypeMapper.selectById(userTypeDm);
            user = new UserEntity();
            Date now = new Date();
            BeanUtils.copyProperties(dto, user);
            String uuid = UUID.randomUUID().toString();
            user.setId(uuid);
            user.setUserTypeName(userType.getTypeName());
            user.setUsername(dto.getUsername());
            user.setPassword(BCrypt.hashpw(dto.getPassword(), BCrypt.gensalt()));
            user.setSex(2L);
            user.setCreateTime(now);
            user.setUpdateTime(now);
            user.setUserTypeDm(userTypeDm);
            userMapper.insert(user);
        } finally {
            lock.unlock();
        }
        lock.unlock();  // 释放锁次数要和lock.lock次数一致
        return R.ok("注册成功");
    }


    @Override
    public R<LoginUserDO> getUserInfo() {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        return R.ok(loginUser);
    }

    @Override
    public R<String> disableUser(String id) {
        // 在发送消息时获取操作人信息
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        String adminId = loginUser.getId();
        UserEntity admin = userMapper.selectById(adminId);
        UserEntity user = userMapper.selectById(id);
        if (admin.getUserTypeDm() <= user.getUserTypeDm()) {
            return R.fail("权限不足，无法禁用用户: " + id);
        }
        if (user.getDisable() == 1L) {
            return R.fail("用户已禁用");
        }
        String jsonPayload = JSON.toJSONString(user);

        String topic = "jy-topic:jy-tag";
        Message<String> msg = MessageBuilder.withPayload(jsonPayload)
                .setHeader(RocketMQHeaders.KEYS, "sync-key-" + System.currentTimeMillis())
                .build();

        rocketMQTemplate.syncSend(topic, msg);
        VirtualThreadUtils.virtualThreadExecutors().execute(() -> {
            String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + loginUser.getUsername() + "禁用用户" + user.getUsername()+"["+id+"]";
            LogUtil.eventLog(loginUser, LogTypeEnum.SYSTEM.getType(), logStr, LogRateEnum.WARN.getRate());
        });
        return R.ok(SystemEnums.DISABLE_USER_SUCCESS.getMsg());
    }

    @Override
    public R<String> cancelDisableUser(String id) {
        // 从Sa-Token获取登录用户ID
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        String AdminId= loginUser.getId();
        UserEntity admin = userMapper.selectById(AdminId);
        UserEntity user = userMapper.selectById(id);
        if(admin.getUserTypeDm()<= user.getUserTypeDm()){
            return R.fail(SystemEnums.NO_PERMISSION_ERROR.getMsg());
        }
        if (user.getDisable() == 0L) {
            return R.fail("用户未禁用,无需启用");
        }
        synchronized (user){
            user.setDisable(0L);
            userMapper.updateById(user);
        }
        VirtualThreadUtils.virtualThreadExecutors().execute(() -> {
            String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + loginUser.getUsername() + "启用用户" + user.getUsername()+"["+id+"]";
            LogUtil.eventLog(loginUser, LogTypeEnum.SYSTEM.getType(), logStr, LogRateEnum.WARN.getRate());
        });
        return R.ok(SystemEnums.ENABLE_USER_SUCCESS.getMsg());
    }

    @Override
    public R<String> updatePassword(String oldPassword, String newPassword, String confirmPassword) {
        // 使用Sa-Token验证登录状态（不再依赖传入的token参数）
        if (!StpUtil.isLogin()) {
            return R.fail(MsgEnum.NOLOGIN_ERROR.getMsg());
        }
        // 验证新密码是否一致
        if (!newPassword.equals(confirmPassword)) {
            return R.fail(SystemEnums.PASSWORD_NOT_SAME_ERROR.getMsg());
        }
        // 从Sa-Token获取登录用户ID
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        UserEntity user = new UserEntity();
        BeanCopyUtils.copy(loginUser,user);
        // 验证旧密码
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            return R.fail(SystemEnums.OLD_PASSWORD_ERROR.getMsg());
        }
        // 更新密码
        user.setPassword(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
        user.setUpdateTime(new Date());
        userMapper.updateById(user);
        // 密码修改成功后，使当前token失效（登出当前用户）
        StpUtil.logout();
        return R.ok(MsgEnum.UPDATEPASSWORD_SUCCESS.getMsg());
    }

    @Override
    public Page<UserEntity> selectUserList(PageParam pageParam, SelectUserListBo dto) {
        if(pageParam == null){
            List<UserEntity> list = userMapper.selectUserList(dto);
            Page<UserEntity> page = new Page<>();
            page.setRecords(list);
            return page;
        }
        return userMapper.selectUserPageList(pageParam.build(),dto);
    }

    @Override
    public R<GetUserByIdVo> getUserById(String id) {
        RBloomFilter<String> bloomFilter = redissonClient.getBloomFilter(BloomFilterEnums.USER.getKey());
        // 步骤1：检查布隆过滤器
        if (!bloomFilter.contains(id)) {
            return R.fail(SystemEnums.NOUSER_ERROR.getMsg()); // 直接拦截不存在的数据
        }
        // 步骤2：查询缓存
        GetUserByIdVo user = RedisUtils.getCacheObject(KeysEnum.USER_BLOOM_FILTER.getKey() + id);
        if (user != null) {
            return R.ok(user);
        }
        // 步骤3：查询数据库
        user = userMapper.selectVoById(id, GetUserByIdVo.class);
        if (user != null) {
            RedisUtils.setCacheObject(KeysEnum.USER_BLOOM_FILTER.getKey() + id, user, Duration.ofMinutes(30));
        } else {
            // 缓存空值，防止重复查询数据库
            RedisUtils.setCacheObject(KeysEnum.USER_BLOOM_FILTER.getKey() + id, null, Duration.ofMinutes(5));
        }
        return R.ok(user);
    }

    @Override
    public R<String> addUserToRedis() {
        List<UserEntity> list = userMapper.selectList();
        RedisUtils.setCacheList("userList",list);
        return R.ok("添加成功");
    }

    @Override
    public R<List<UserEntity>> getUserListFromRedis() {
        List<UserEntity> list = RedisUtils.getCacheList("userList");
        return R.ok(list);
    }

    @Override
    public R<UserEntity> getUserByIdFromRedis(String id) {
        List<UserEntity> list = RedisUtils.getCacheList("userList");
        return R.ok(list.stream().filter(user -> user.getId().equals(id)).findFirst().orElse(null));
    }

    @Override
    public R<String> updateUserInfo(UpdateInfoBo dto) {
        RLock lock = redissonClient.getLock("myLock");
        try {
            // 尝试加锁，等待最多 10 秒，锁定时间为 30 秒（推荐大家去了解一下源码）
//            if (lock.tryLock(10, 30, TimeUnit.SECONDS)) {  //无看门狗机制，若要使用看门狗机制，可以删除30
            if (lock.tryLock(10, TimeUnit.SECONDS)) {
                try {
                    // 执行业务逻辑
                    System.out.println("获取锁成功，执行任务...");
                    LoginUserDO loginUser = LoginHelper.getLoginUser();
                    UserEntity user = userMapper.selectById(loginUser.getId());
                    BeanUtils.copyProperties(dto, user);
                    if (dto.getBirthday() != null) {
                        SimpleDateFormat sdf = new SimpleDateFormat(FormatsType.YYYY_MM_DD.getTimeFormat());
                        String birthdayStr = sdf.format(dto.getBirthday());
                        user.setBirthday(birthdayStr);
                    }
                    user.setUpdateTime(new Date());
                    userMapper.updateById(user);
                    RedisUtils.deleteObject(KeysEnum.USER_BLOOM_FILTER.getKey() + loginUser.getId());
                } finally {
                    lock.unlock();
                }
            }else {
                return R.fail(SystemEnums.GET_LOCK_FAIL.getMsg());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return R.ok(SystemEnums.UPDATE_USERINFO_SUCCESS.getMsg());
    }
}