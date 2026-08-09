package com.example.user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.bloomFilter.BloomFilterEnums;
import com.example.common.bloomFilter.BloomFilterUtil;
import com.example.common.domain.R;
import com.example.common.enums.KeysEnum;
import com.example.common.enums.MsgEnum;
import com.example.common.enums.SystemEnums;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.common.redis.utils.RedisUtils;
import com.example.common.saToken.domain.LoginUserDO;
import com.example.common.saToken.utils.LoginHelper;
import com.example.common.utils.BeanCopyUtils;
import com.example.common.utils.Snowflake.IdUtils;
import com.example.user.mapper.UserMapper;
import com.example.user.mapper.UserTypeMapper;
import com.example.user.pojo.Do.UserDo;
import com.example.user.pojo.Do.UserTypeDo;
import com.example.user.pojo.dto.user.SelectUserListDto;
import com.example.user.pojo.dto.user.UserRegisterDto;
import com.example.user.pojo.vo.user.GetUserByIdVo;
import com.example.user.service.UserService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.apache.rocketmq.spring.support.RocketMQHeaders;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    @Resource
    private BloomFilterUtil bloomFilterUtil;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private UserTypeMapper userTypeMapper;

    @PostConstruct
    public void init() {
        RBloomFilter<String> oldUserFilter = redissonClient.getBloomFilter(BloomFilterEnums.USER.getKey());
        RBloomFilter<String> oldSystemFilter = redissonClient.getBloomFilter(BloomFilterEnums.SYSTEM.getKey());
        oldUserFilter.delete();
        oldSystemFilter.delete();
        // 初始化用户布隆过滤器
        initUserBloomFilter();
        // 初始化其他布隆过滤器（例如系统布隆过滤器）
        initSystemBloomFilter();
    }

    private void initUserBloomFilter() {
        RBloomFilter<String> bloomFilter = bloomFilterUtil.create(BloomFilterEnums.USER.getKey(), BloomFilterEnums.USER.getExpectedInsertions(), BloomFilterEnums.USER.getFalseProbability());
        List<String> userIdList = userMapper.selectUserIdList();
        userIdList.forEach(bloomFilter::add);
//        for (String userId : userIdList) {
//            bloomFilter.add(userId);
//        }
    }

    private void initSystemBloomFilter() {
        RBloomFilter<String> bloomFilter = bloomFilterUtil.initBloomFilter(BloomFilterEnums.SYSTEM.getExpectedInsertions(), BloomFilterEnums.SYSTEM.getFalseProbability());
        List<String> userIdList = userMapper.selectUserIdList();
        userIdList.forEach(bloomFilter::add);
//        for (String userId : userIdList) {
//            bloomFilter.add(userId);
//        }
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
        UserDo admin = userMapper.selectById(adminId);
        UserDo user = userMapper.selectById(id);
        if (admin.getUserTypeDm() <= user.getUserTypeDm()) {
            return R.fail("权限不足，无法禁用用户: " + id);
        }
        String jsonPayload = JSON.toJSONString(user);

        String topic = "jy-topic:jy-tag";
        Message<String> msg = MessageBuilder.withPayload(jsonPayload)
                .setHeader(RocketMQHeaders.KEYS, "sync-key-" + System.currentTimeMillis())
                .build();

        rocketMQTemplate.syncSend(topic, msg);
        return R.ok(SystemEnums.DISABLE_USER_SUCCESS.getMsg());
    }

    @Override
    public R<String> cancelDisableUser(String id) {
        // 从Sa-Token获取登录用户ID
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        String AdminId= loginUser.getId();
        UserDo admin = userMapper.selectById(AdminId);
        UserDo user = userMapper.selectById(id);
        if(admin.getUserTypeDm()<= user.getUserTypeDm()){
            return R.fail(SystemEnums.NO_PERMISSION_ERROR.getMsg());
        }
        user.setDisable(0L);
        userMapper.updateById(user);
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
        UserDo user = new UserDo();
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
    public Page<UserDo> selectUserList(PageParam pageParam, SelectUserListDto dto) {
        if(pageParam == null){
            List<UserDo> list = userMapper.selectUserList(dto);
            Page<UserDo> page = new Page<>();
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
    public R<String> register(UserRegisterDto dto) {
        // 验证密码是否一致
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            return R.fail("两次输入的密码不一致");
        }
        // 检查用户名是否已存在
        UserDo user = userMapper.selectOne(new LambdaQueryWrapper<UserDo>().eq(UserDo::getUsername, dto.getUsername()));
        if (user != null) {
            return R.fail("用户名已存在");
        }
        Long userTypeDm = 1L;
        UserTypeDo userType= userTypeMapper.selectById(userTypeDm);
        user = new UserDo();
        Date now = new Date();
        BeanUtils.copyProperties(dto, user);
        String uuid = IdUtils.generateIdStr();
        user.setId(uuid);
        user.setUserTypeName(userType.getTypeName());
        user.setUsername(dto.getUsername());
        user.setPassword(org.mindrot.jbcrypt.BCrypt.hashpw(dto.getPassword(), org.mindrot.jbcrypt.BCrypt.gensalt()));
        user.setSex(2L);
        user.setCreateTime(now);
        user.setUpdateTime(now);
        user.setUserTypeDm(userTypeDm);
        userMapper.insert(user);
        return R.ok("注册成功");
    }
}