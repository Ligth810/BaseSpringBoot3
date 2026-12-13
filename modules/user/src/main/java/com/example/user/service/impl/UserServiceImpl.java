package com.example.user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.example.api.domain.bo.PushPayloadDTO;
import com.example.api.service.MessageService;
import com.example.common.core.constant.Constants;
import com.example.common.core.constant.GlobalConstants;
import com.example.common.log.enums.LogTypeEnum;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.api.service.SearchApiService;
import com.example.common.core.enums.*;
import com.example.common.core.utils.DateUtils;
import com.example.common.log.enums.LogRateEnum;
import com.example.common.log.util.LogUtil;
import com.example.common.redis.bloomFilter.BloomFilterEnums;
import com.example.common.core.domain.R;
import com.example.common.redis.utils.RedisUtils;
import com.example.common.satoken.domain.LoginUserDO;
import com.example.common.satoken.utils.LoginHelper;
import com.example.common.core.utils.BeanCopyUtils;
import com.example.user.bo.user.*;
import com.example.user.entity.UserEntity;
import com.example.user.mapper.UserMapper;
import com.example.user.mapper.UserTypeMapper;
import com.example.user.entity.UserTypeEntity;
import com.example.user.vo.user.GetUserListVo;
import com.example.user.vo.user.GetUserByIdVo;
import com.example.user.vo.user.OnlineUserVo;
import com.example.user.service.UserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.Executor;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private SearchApiService searchApiService;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private UserTypeMapper userTypeMapper;

    @Resource(name = "taskExecutor")
    private Executor taskExecutor;

    @Resource
    private MessageService messageService;

    @Resource(name = "scheduledExecutorService")
    private ScheduledExecutorService scheduledExecutorService;

    private final ReentrantLock lock = new ReentrantLock(); //传入true表示公平锁

    @Override
    public Page<GetUserListVo> getUserList(GetUserListBo bo) {
        // 插入搜索记录
        searchApiService.insertSearch(LoginHelper.getUserId(), bo.getKeyword(), SearchEnum.USER.getMsg());
        // 获取分页数据
        return userMapper.getUserList(bo.build(), bo);
    }

    @Override
    public Page<GetUserListVo> getUserRecycleList(GetUserListBo bo) {
        // 获取分页数据
        return userMapper.getUserRecycleList(bo.build(), bo);
    }

    @Override
    public R<String> register(UserRegisterBo bo) {
        // 验证密码是否一致
        if (!bo.getPassword().equals(bo.getConfirmPassword())) {
            return R.fail("两次输入的密码不一致");
        }
        lock.lock();
        try {
            // 检查用户名是否已存在
            UserEntity user = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, bo.getUsername()));
            if (user != null) {
                return R.fail("用户名已存在");
            }
            Long userTypeDm = 1L;
            UserTypeEntity userType = userTypeMapper.selectById(userTypeDm);
            user = new UserEntity();
            BeanUtils.copyProperties(bo, user);
            user.setUserTypeName(userType.getTypeName());
            user.setUsername(bo.getUsername());
            user.setName("用户" + DateUtils.dateTimeNow());
            user.setPassword(org.mindrot.jbcrypt.BCrypt.hashpw(bo.getPassword(), org.mindrot.jbcrypt.BCrypt.gensalt()));
            user.setSex(2L);
            String dateTime = DateUtils.getTime();
            user.setCreateTime(dateTime);
            user.setUpdateTime(dateTime);
            user.setUserTypeDm(userTypeDm);
            String logStr = "[" + dateTime + "]" + bo.getUsername() + "完成用户注册";
            LogUtil.eventLog(null,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.INFO.getRate());
            userMapper.insert(user);
        } finally {
            lock.unlock();
        }
        return R.ok("注册成功");
    }


    @Override
    public R<LoginUserDO> getUserInfo() {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        return R.ok(loginUser);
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
        UserEntity user = userMapper.selectById(loginUser.getId());
        if (user == null) {
            return R.fail(SystemEnums.NOUSER_ERROR.getMsg());
        }
        // 验证旧密码
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            return R.fail(SystemEnums.OLD_PASSWORD_ERROR.getMsg());
        }
        // 更新密码
        user.setPassword(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
        user.setUpdateTime(DateUtils.getTime());
        userMapper.updateById(user);
        // 密码修改成功后，使当前token失效（登出当前用户）
        StpUtil.logout();
        return R.ok(MsgEnum.UPDATEPASSWORD_SUCCESS.getMsg());
    }

    @Override
    public R<GetUserByIdVo> getUserById(Long id) {
        RBloomFilter<Long> bloomFilter = redissonClient.getBloomFilter(BloomFilterEnums.USER.getKey());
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
    public R<String> updateUserInfo(UpdateInfoBo bo) {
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
                    BeanUtils.copyProperties(bo, user);
                    if (bo.getBirthday() != null) {
                        String birthdayStr = DateUtils.formatDate(bo.getBirthday());
                        user.setBirthday(birthdayStr);
                    }
                    user.setUpdateTime(DateUtils.getTime());
                    userMapper.updateById(user);
                    BeanCopyUtils.copy(user, loginUser);
                    LoginHelper.setLoginUser(loginUser);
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

    @Override
    public R<String> deleteUserByAdmin(String id) {
        // 权限校验
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        Long userTypeDm = loginUser.getUserTypeDm();
        UserEntity user = userMapper.selectById(id);
        UserTypeEntity userTypeAdmin= userTypeMapper.selectById(userTypeDm);
        if (userTypeDm != 3) {
            return R.fail("您没有权限");
        }
        taskExecutor.execute(() -> {
            String logStr = "[" + DateUtils.getTime() + "]" + userTypeAdmin.getTypeName()+loginUser.getUsername() + "彻底删除用户" + user.getUsername()+"["+id+"]";
            LogUtil.eventLog(loginUser,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.WARN.getRate());
            userMapper.deleteById(id);
        });
        return R.ok("删除用户成功");
    }


    @Override
    public R<String> recoverUserByAdmin(String id) {
        // 权限校验
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        Long userTypeDm = loginUser.getUserTypeDm();
        UserEntity user = userMapper.selectById(id);
        UserTypeEntity userTypeAdmin= userTypeMapper.selectById(userTypeDm);
        if (userTypeDm != 3) {
            return R.fail("您没有权限");
        }
        String logStr = "[" + DateUtils.getTime() + "]" + userTypeAdmin.getTypeName()+loginUser.getUsername() + "恢复用户" + user.getUsername()+"["+id+"]";
        LogUtil.eventLog(loginUser,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.WARN.getRate());
        user.setDeleted(0L);
        userMapper.updateById(user);
        return R.ok("恢复用户成功");
    }

    @Override
    public R<String> deleteUser(String id) {
        // 权限校验
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        Long userTypeDm = loginUser.getUserTypeDm();
        UserEntity user = userMapper.selectById(id);
        UserTypeEntity userTypeAdmin= userTypeMapper.selectById(userTypeDm);
        if (userTypeDm <=user.getUserTypeDm()) {
            return R.fail("您没有权限");
        }
        String logStr = "[" + DateUtils.getTime() + "]" + userTypeAdmin.getTypeName()+loginUser.getUsername() + "删除用户" + user.getUsername()+"["+id+"]";
        LogUtil.eventLog(loginUser,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.WARN.getRate());
        user.setDeleted(1L);
        userMapper.updateById(user);
        return R.ok("删除用户成功");
    }

    @Override
    public R<String> deleteUsersByAdmin(List<String> ids) {
        // 权限校验
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        Long userTypeDm = loginUser.getUserTypeDm();
        UserTypeEntity userTypeAdmin = userTypeMapper.selectById(userTypeDm);
        if (userTypeDm != 3) {
            return R.fail("您没有权限");
        }
        // 批量查询用户（用于日志）
        List<UserEntity> users = userMapper.selectByIds(ids);
        // 批量删除
        String usernameList = users.stream()
                .map(UserEntity::getUsername)
                .collect(Collectors.joining("、"));
        String logStr = "[" + DateUtils.getTime() + "]" + userTypeAdmin.getTypeName() + loginUser.getUsername() + "彻底删除用户" + usernameList + "[" + ids + "]";
        // 日志记录仍按单个用户写入（保持原逻辑，逐条）
        users.forEach(user -> LogUtil.eventLog(loginUser,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.WARN.getRate()));
        // 批量删除用户
        userMapper.deleteByIds(ids);
        return R.ok("删除用户成功，共删除 " + users.size() + " 个用户");
    }

    @Override
    public R<String> recoverUsersByAdmin(List<String> ids) {
        // 权限校验
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        Long userTypeDm = loginUser.getUserTypeDm();
        // 权限校验
        UserTypeEntity userTypeAdmin = userTypeMapper.selectById(userTypeDm);
        if (userTypeDm != 3) {
            return R.fail("您没有权限");
        }
        // 批量查询用户
        List<UserEntity> users = userMapper.selectByIds(ids);
        // 批量恢复（deleted = 0）
        userMapper.update(new LambdaUpdateWrapper<UserEntity>().in(UserEntity::getId, ids).set(UserEntity::getDeleted, 0L));
        // 记录日志
        String usernameList = users.stream()
                .map(UserEntity::getUsername)
                .collect(Collectors.joining("、"));
        String logStr = "[" + DateUtils.getTime() + "]" + userTypeAdmin.getTypeName() + loginUser.getUsername() + "恢复用户" + usernameList + "[" + ids + "]";
        users.forEach(user -> LogUtil.eventLog(loginUser,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.WARN.getRate()));
        return R.ok("恢复用户成功，共恢复 " + users.size() + " 个用户");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<String> deleteUsers(List<String> ids) {
        // 权限校验（管理员只能删比自己级别低的用户）
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        Long userTypeDm = loginUser.getUserTypeDm();
        UserTypeEntity userTypeAdmin = userTypeMapper.selectById(userTypeDm);
        // 批量查询用户
        List<UserEntity> users = userMapper.selectByIds(ids);
        // 逐个校验权限：不能删同级或更高级别
        List<UserEntity> noPermissionList = users.stream()
                .filter(u -> userTypeDm <= u.getUserTypeDm())
                .toList();
        if (!noPermissionList.isEmpty()) {
            String noPermissionNames = noPermissionList.stream()
                    .map(UserEntity::getUsername)
                    .collect(Collectors.joining("、"));
            return R.fail("您没有权限删除用户：[" + noPermissionNames + "]");
        }
        // 批量逻辑删除（deleted = 1）
        userMapper.update(new LambdaUpdateWrapper<UserEntity>().in(UserEntity::getId, ids).set(UserEntity::getDeleted, 1L));
        // 记录日志
        String usernameList = users.stream()
                .map(UserEntity::getUsername)
                .collect(Collectors.joining("、"));
        String logStr = "[" + DateUtils.getTime() + "]" + userTypeAdmin.getTypeName() + loginUser.getUsername() + "删除用户" + usernameList + "[" + ids + "]";
        users.forEach(user -> LogUtil.eventLog(loginUser,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.WARN.getRate()));
        return R.ok("删除用户成功，共删除 " + users.size() + " 个用户");
    }

    @Override
    public void updateAvatar(String avatarUrl) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        UserEntity user = userMapper.selectById(loginUser.getId());
        user.setUserPic(avatarUrl);
        userMapper.updateById(user);
        loginUser.setUserPic(avatarUrl);
        LoginHelper.setLoginUser(loginUser);
    }

    @Override
    public R<String> addSystemAdmin(String id) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        String adminUserName = loginUser.getUsername();
        Long typeDm = loginUser.getUserTypeDm();
        if (typeDm < 3) {
            return R.fail("您没有权限");
        }
        UserTypeEntity userTypeAdmin= userTypeMapper.selectById(typeDm);
        UserEntity user = userMapper.selectById(id);
        Long userTypeDm = 2L;
        UserTypeEntity userType= userTypeMapper.selectById(userTypeDm);
        user.setUserTypeDm(userTypeDm);
        user.setUserTypeName(userType.getTypeName());
        String logStr = "[" + DateUtils.getTime() + "]" + userTypeAdmin.getTypeName()+adminUserName + "设置用户" + user.getUsername() + "为系统管理员";
        LogUtil.eventLog(loginUser,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.WARN.getRate());
        userMapper.updateById(user);
        return R.ok("设置成功");
    }

    @Override
    public R<String> removeSystemAdmin(String id) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        String adminUserName = loginUser.getUsername();
        Long typeDm = loginUser.getUserTypeDm();
        if (typeDm != 3) {
            return R.fail("您没有权限");
        }
        UserEntity user = userMapper.selectById(id);
        Long userTypeDm = 1L;
        UserTypeEntity userTypeAdmin= userTypeMapper.selectById(typeDm);
        UserTypeEntity userType= userTypeMapper.selectById(userTypeDm);
        user.setUserTypeDm(userTypeDm);
        user.setUserTypeName(userType.getTypeName());
        String logStr = "[" + DateUtils.getTime() + "]" + userTypeAdmin.getTypeName()+adminUserName + "撤销" + user.getUsername() + "的系统管理员身份";
        LogUtil.eventLog(loginUser,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.WARN.getRate());
        userMapper.updateById(user);
        return R.ok("撤销成功");
    }

    @Override
    public R<String> resetLoginFailure(String username) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        String adminUserName = loginUser.getUsername();
        Long typeDm = loginUser.getUserTypeDm();
        UserTypeEntity userType = userTypeMapper.selectById(typeDm);
        if (typeDm < 2) {
            return R.fail("您没有权限");
        }
        // 检查用户是否存在
        LambdaQueryWrapper<UserEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(UserEntity::getUsername, username);
        UserEntity user = userMapper.selectOne(lambdaQueryWrapper);
        if (user == null) {
            return R.fail("用户不存在");
        }
        try {
            // 1. 重置用户名的锁定
            String usernameFailKey = "login:fail:" + username;
            String usernameLockKey = "login:lock:" + username;
            RedisUtils.deleteObject(usernameFailKey);
            RedisUtils.deleteObject(usernameLockKey);

            // 2. 如果用户有手机号，也重置手机号的锁定
            if (StringUtils.hasText(user.getPhone())) {
                String phoneFailKey = "login:fail:phone:" + user.getPhone();
                String phoneLockKey = "login:lock:" + user.getPhone();
                RedisUtils.deleteObject(phoneFailKey);
                RedisUtils.deleteObject(phoneLockKey);
            }

            // 记录操作日志
            String logStr = String.format("[%s]管理员 %s 重置了用户 %s 的登录失败次数（用户名和手机号）",
                    DateUtils.getTime(), adminUserName, username);
            LogUtil.eventLog(loginUser,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.WARN.getRate());
            return R.ok("已成功重置用户 " + username + " 的登录失败次数");
        } catch (Exception e) {
            return R.fail("重置用户登录失败次数失败");
        }
    }

    @Override
    public R<String> addUser(AddUserBo bo) {
        try {
            LoginUserDO loginUser = LoginHelper.getLoginUser();
            String adminUserName = loginUser.getUsername();
            Long typeDm = loginUser.getUserTypeDm();
            Long userTypeDm = 1L;
            UserTypeEntity userTypeUser= userTypeMapper.selectById(userTypeDm);
            if (typeDm < 2) {
                return R.fail("您没有权限");
            }
            LambdaQueryWrapper<UserEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(UserEntity::getUsername, bo.getUsername());
            UserEntity user = userMapper.selectOne(lambdaQueryWrapper);
            if (user != null) {
                return R.fail("用户已存在");
            }
            user = new UserEntity();
            BeanUtils.copyProperties(bo, user);
            if(bo.getSex()==null){
                user.setSex(2L);
            }
            if (bo.getBirthday() != null) {
                String birthdayStr = DateUtils.formatDate(bo.getBirthday());
                user.setBirthday(birthdayStr);
            }
            user.setPassword(org.mindrot.jbcrypt.BCrypt.hashpw(bo.getPassword(), org.mindrot.jbcrypt.BCrypt.gensalt()));
            String dateTime = DateUtils.getTime();
            user.setCreateTime(dateTime);
            user.setUpdateTime(dateTime);
            user.setUserTypeDm(userTypeDm);
            user.setUserTypeName(userTypeUser.getTypeName());
            String logStr = "[" + dateTime + "]管理员 " + adminUserName + "添加用户 " + bo.getUsername();
            LogUtil.eventLog(loginUser,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.INFO.getRate());
            userMapper.insert(user);
            return R.ok("添加用户成功");
        }
        catch (Exception e) {
            return R.fail("添加用户失败",e.getMessage());
        }
    }

    @Override
    public R<String> resetUserPassword(String username) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        String adminUserName = loginUser.getUsername();
        Long typeDm = loginUser.getUserTypeDm();
        if (typeDm < 2) {
            return R.fail("您没有权限");
        }
        String password = ResetPasswordEnum.PASSWORD.getMsg();
        LambdaQueryWrapper<UserEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(UserEntity::getUsername, username);
        UserEntity user = userMapper.selectOne(lambdaQueryWrapper);
        if (user == null) {
            return R.fail("用户不存在");
        }
        user.setPassword(org.mindrot.jbcrypt.BCrypt.hashpw(password, org.mindrot.jbcrypt.BCrypt.gensalt()));
        user.setUpdateTime(DateUtils.getTime());
        String logStr = "[" + DateUtils.getTime() + "]管理员 " + adminUserName + "重置了用户 " + username + " 的密码";
        LogUtil.eventLog(loginUser,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.WARN.getRate());
        userMapper.updateById(user);
        return R.ok("重置用户密码成功");
    }

     @Override
    public R<String> disableUser(Long id) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        Long AdminId = loginUser.getId();
        UserEntity admin = userMapper.selectById(AdminId);
        UserEntity user = userMapper.selectById(id);
        if(admin.getUserTypeDm()<= user.getUserTypeDm()){
            return R.fail("您没有权限");
        }
        user.setDisable(1L);
        String logStr = "[" + DateUtils.getTime() + "]"+admin.getUserTypeName() + admin.getUsername() + "禁用了用户 " + user.getUsername();
        LogUtil.eventLog(loginUser,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.WARN.getRate());
        userMapper.updateById(user);
        return R.ok("禁用用户成功");
    }

    @Override
    public R<String> cancelDisableUser(Long id) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        Long AdminId = loginUser.getId();
        UserEntity admin = userMapper.selectById(AdminId);
        UserEntity user = userMapper.selectById(id);
        if(admin.getUserTypeDm()<= user.getUserTypeDm()){
            return R.fail("您没有权限");
        }
        user.setDisable(0L);
        String logStr = "[" + DateUtils.getTime() + "]"+admin.getUserTypeName() + admin.getUsername() + "取消禁用了用户 " + user.getUsername();
        LogUtil.eventLog(loginUser,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.WARN.getRate());
        userMapper.updateById(user);
        return R.ok("取消禁用用户成功");
    }

    @Override
    public R<String> deleteByPassword(String password, String captcha, String captchaKey, String token) {
        // 从token中解析用户名
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        String adminUserName = loginUser.getUsername();
        Long typeDm = loginUser.getUserTypeDm();
        UserEntity user = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, adminUserName));
        if (user == null) {
            return R.fail("用户不存在");
        }
        if (typeDm == 3) {
            return R.fail("您是超级管理员，不能注销账号！");
        }
        if (!org.mindrot.jbcrypt.BCrypt.checkpw(password, user.getPassword())) {
            return R.fail("密码错误");
        }
        String storedCaptcha = RedisUtils.getCacheObject("captcha:" + captchaKey);
        if (storedCaptcha == null) {
            return R.fail("验证码已过期");
        }
        if (!captcha.equalsIgnoreCase(storedCaptcha)) {
            return R.fail("验证码错误");
        }
        RedisUtils.deleteObject("captcha:" + captchaKey);
        taskExecutor.execute(() -> {
            String logStr = "[" + DateUtils.getTime() + "]" + "用户"+adminUserName + "注销账号";
            LogUtil.eventLog(loginUser,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.WARN.getRate());
            userMapper.deleteById(user.getId());
        });
        return R.ok("注销账户成功");
    }

    @Override
    public R<String> deleteByPhone(String phone, String code, String token) {
        // 从token中解析用户名
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        String adminUserName = loginUser.getUsername();
        Long typeDmAdmin = loginUser.getUserTypeDm();
        UserEntity user = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, adminUserName));
        if (user == null) {
            return R.fail("用户不存在");
        }
        if (typeDmAdmin == 3) {
            return R.fail("您是超级管理员，不能注销账号！");
        }
        String key = SmsEnum.PREFIX_VERIFICATION_CODE.getMsg() + phone;
        String storedCode = RedisUtils.getCacheObject(key);
        if (storedCode == null) {
            return R.fail("验证码已过期");
        }
        if (!code.equals(storedCode)) {
            // 验证码错误，处理失败计数
            return R.fail("验证码错误");
        }
        RedisUtils.deleteObject(key);
        taskExecutor.execute(() -> {
            String logStr = "[" + DateUtils.getTime() + "]" + "用户"+adminUserName + "注销账号";
            LogUtil.eventLog(loginUser,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.WARN.getRate());
            userMapper.deleteById(user.getId());
        });
        return R.ok("注销账户成功");
    }

    @Override
    public R<String> changeEmail(String email, String code) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        if (StrUtil.isBlank(email) || StrUtil.isBlank(code)) {
            return R.fail("邮箱或验证码不能为空");
        }
        // 查询用户
        UserEntity user1 = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getEmail, email));
        if (user1 != null) {
            return R.fail("邮箱已与其他账号绑定");
        }
        String redisKey = GlobalConstants.CAPTCHA_CODE_KEY + email;
        String storedCode = RedisUtils.getCacheObject(redisKey);
        if (StrUtil.isBlank(storedCode)) {
            return R.fail("验证码已过期或不存在");
        }
        if (!code.equals(storedCode)) {
            return R.fail("验证码不正确");
        }
        UserEntity user = userMapper.selectById(loginUser.getId());
        user.setEmail(email);
        user.setUpdateTime(DateUtils.getTime());
        userMapper.updateById(user);
        loginUser.setEmail(email);
        LoginHelper.setLoginUser(loginUser);
        // 验证成功后删除验证码（防止重复使用）
        RedisUtils.deleteObject(redisKey);
        String logStr = "[" + DateUtils.getTime() + "]" + loginUser.getUserTypeName() + loginUser.getUsername() + "修改了邮箱信息";
        LogUtil.eventLog(loginUser,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.INFO.getRate());
        return R.ok("修改邮箱成功");
    }

    @Override
    public R<String> deleteEmail(String email, String code) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        if (StrUtil.isBlank(email) || StrUtil.isBlank(code)) {
            return R.fail("邮箱或验证码不能为空");
        }
        String redisKey = GlobalConstants.CAPTCHA_CODE_KEY + email;
        String storedCode = RedisUtils.getCacheObject(redisKey);
        if (StrUtil.isBlank(storedCode)) {
            return R.fail("验证码已过期或不存在");
        }
        if (!code.equals(storedCode)) {
            return R.fail("验证码不正确");
        }
        LambdaUpdateWrapper<UserEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(UserEntity::getId, loginUser.getId()).set(UserEntity::getEmail, null).set(UserEntity::getUpdateTime, DateUtils.getTime());
        userMapper.update(null, updateWrapper);
        loginUser.setEmail(null);
        LoginHelper.setLoginUser(loginUser);
        // 验证成功后删除验证码
        RedisUtils.deleteObject(redisKey);
        String logStr = "[" + DateUtils.getTime() + "]" + loginUser.getUserTypeName() + loginUser.getUsername() + "解绑了邮箱信息";
        LogUtil.eventLog(loginUser,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.WARN.getRate());
        return R.ok("解绑邮箱成功");
    }

    @Override
    public R<String> emailResetPassword(EmailResetPasswordBo bo) {
        LambdaQueryWrapper<UserEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(UserEntity::getEmail, bo.getEmail());
        UserEntity user = userMapper.selectOne(lambdaQueryWrapper);
        if (user == null){
            return R.fail("该邮箱尚未绑定账号");
        }
        String redisKey = GlobalConstants.CAPTCHA_CODE_KEY + bo.getEmail();
        String storedCode = RedisUtils.getCacheObject(redisKey);
        if (StrUtil.isBlank(storedCode)) {
            return R.fail("验证码已过期或不存在");
        }
        if (!bo.getCode().equals(storedCode)) {
            return R.fail("验证码不正确");
        }
        if (!bo.getNewPassword().equals(bo.getConfirmPassword())) {
            return R.fail("新密码与确认密码不一致");
        }
        user.setPassword(org.mindrot.jbcrypt.BCrypt.hashpw(bo.getNewPassword(), org.mindrot.jbcrypt.BCrypt.gensalt()));
        user.setUpdateTime(DateUtils.getTime());
        userMapper.updateById(user);
        RedisUtils.deleteObject(redisKey);
        String logStr = "[" + DateUtils.getTime() + "]" + user.getUserTypeName() + user.getUsername() + "通过邮箱重置密码";
        LogUtil.eventLog(LoginHelper.getLoginUser(),LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.WARN.getRate());
        return R.ok("重置密码成功");
    }

    @Override
    public R<String> bindPhone(BindPhoneBo bo) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        UserEntity currentUser = userMapper.selectById(loginUser.getId());
        // 检查用户是否已经绑定手机号
        if (currentUser.getPhone() != null && !currentUser.getPhone().isEmpty()) {
            return R.fail("您已经绑定了手机号");
        }
        // 从Redis获取验证码并验证
        String key = SmsEnum.PREFIX_VERIFICATION_CODE.getMsg() + bo.getPhone();
        String storedCode = RedisUtils.getCacheObject(key);
        if (storedCode == null) {
            return R.fail("验证码已过期，请重新获取");
        }
        if (!bo.getCode().equals(storedCode)) {
            // 验证码错误，可以添加错误计数逻辑
            return R.fail("验证码错误");
        }
        // 验证成功后删除验证码
        RedisUtils.deleteObject(key);
        // 检查该手机号是否已被其他账号绑定
        UserEntity existingUser = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getPhone, bo.getPhone()));
        if (existingUser != null) {
            return R.fail("该手机号已被其他账号绑定");
        }
        // 更新用户手机号
        currentUser.setPhone(bo.getPhone());
        currentUser.setUpdateTime(DateUtils.getTime());
        userMapper.updateById(currentUser);
        loginUser.setPhone(bo.getPhone());
        LoginHelper.setLoginUser(loginUser);
        String logStr = "[" + DateUtils.getTime() + "]" + currentUser.getUsername() + "绑定了手机号";
        LogUtil.eventLog(loginUser,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.INFO.getRate());
        return R.ok("手机号绑定成功");
    }

    @Override
    public R<String> unbindPhone(UnbindPhoneBo bo) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        UserEntity currentUser = userMapper.selectById(loginUser.getId());
        // 检查用户是否已经绑定手机号
        String boundPhone = currentUser.getPhone();
        if (boundPhone == null || boundPhone.trim().isEmpty()) {
            return R.fail("您尚未绑定手机号，无需解绑");
        }
        // 从Redis获取验证码并验证
        String key = SmsEnum.PREFIX_VERIFICATION_CODE.getMsg() + currentUser.getPhone();
        String storedCode = RedisUtils.getCacheObject(key);
        if (storedCode == null) {
            return R.fail("验证码已过期，请重新获取");
        }
        if (!bo.getCode().equals(storedCode)) {
            // 验证码错误，可以添加错误计数逻辑
            return R.fail("验证码错误");
        }
        // 验证成功后删除验证码
        RedisUtils.deleteObject(key);
        // 更新用户手机号
        currentUser.setPhone("");
        currentUser.setUpdateTime(DateUtils.getTime());
        userMapper.updateById(currentUser);
        loginUser.setPhone(null);
        LoginHelper.setLoginUser(loginUser);
        // 记录操作日志
        String logStr = "[" + DateUtils.getTime() + "]" + currentUser.getUsername() + "解绑了手机号";
        LogUtil.eventLog(loginUser,LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.WARN.getRate());
        return R.ok("手机号解绑成功");
    }

    @Override
    public R<String> phoneResetPassword(PhoneResetPasswordBo bo) {
        LambdaQueryWrapper<UserEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(UserEntity::getPhone, bo.getPhone());
        UserEntity user = userMapper.selectOne(lambdaQueryWrapper);
        if (user == null){
            return R.fail("该手机号尚未绑定账号");
        }
        String key = SmsEnum.PREFIX_VERIFICATION_CODE.getMsg() + bo.getPhone();
        String storedCode = RedisUtils.getCacheObject(key);
        if (storedCode == null) {
            return R.fail("验证码已过期，请重新获取");
        }
        if (!bo.getCode().equals(storedCode)) {
            // 验证码错误，可以添加错误计数逻辑
            return R.fail("验证码错误");
        }
        if(!bo.getNewPassword().equals(bo.getConfirmPassword())){
            return R.fail("新密码与确认密码不一致");
        }
        user.setPassword(org.mindrot.jbcrypt.BCrypt.hashpw(bo.getNewPassword(), org.mindrot.jbcrypt.BCrypt.gensalt()));
        user.setUpdateTime(DateUtils.getTime());
        userMapper.updateById(user);
        RedisUtils.deleteObject(key);
        String logStr = "[" + DateUtils.getTime() + "]" + user.getUserTypeName() + user.getUsername() + "通过手机号重置密码";
        LogUtil.eventLog(LoginHelper.getLoginUser(),LogTypeEnum.SYSTEM.getType(),logStr, LogRateEnum.WARN.getRate());
        return R.ok("重置密码成功");
    }

    @Override
    public R<String> kickoutUser(String username) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        if (loginUser.getUsername().equals(username)) {
            return R.fail("不能踢当前用户");
        }
        if (!StpUtil.isLogin(username)){
            return R.fail("用户未登录");
        }
        // 检查用户是否存在
        UserEntity user = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, username));
        if (loginUser.getUserTypeDm() <= user.getUserTypeDm()) {
            return R.fail("您的权限不足");
        }
        StpUtil.kickout(username);
        RedisUtils.setCacheObject(KeysEnum.KICKOUT_KEY.getKey()+username, username, Duration.ofMinutes(Constants.KICKOUT_WAITTIME));
        String logStr = "[" + DateUtils.getTime() + "]" + loginUser.getUsername() + "将用户" + username + "踢下线";
        LogUtil.eventLog(loginUser, LogTypeEnum.SYSTEM.getType(), logStr, LogRateEnum.WARN.getRate());
        messageService.publishMessage(
                List.of(user.getId()),
                PushPayloadDTO.of(
                        PushTypeEnum.MESSAGE,
                        PushSourceEnum.BACKEND,
                        user.getName()+MsgEnum.KICKOUT_MSG.getMsg(),
                        null
                )
        );
        return R.ok("踢人下线成功");
    }

    /**
     * 获取在线用户列表
     *
     * @description 基于 Sa-Token 的 Redis 会话搜索实现：token 仍存在即视为在线，
     * 同一账号多端登录（is-share=false 每次登录新建 token）会出现多行，每行一个会话
     * @author 黄家力
     * @date 2026/12/12 10:30
     * @return R<List<OnlineUserVo>>
     */
    @Override
    public R<List<OnlineUserVo>> getOnlineUserList() {
        List<OnlineUserVo> list = new ArrayList<>();
        // 搜索 Redis 中所有登录 token 的 key，格式：satoken:login:token:<tokenValue>
        // satoken是token-name，在yml中可以修改，不同项目最好用不同的token-name，防止拿到其他项目的token
        // StpUtil.searchTokenValue可以直接根据本项目的token-name搜索所有属于该token-name下的token-value
        List<String> keys = StpUtil.searchTokenValue("", 0, -1, false);
        for (String key : keys) {
            String tokenValue = key.substring(key.lastIndexOf(":") + 1);
            // 残留/被踢/过期的 token 取会话时会抛异常（不止 NotLoginException），跳过即可
            LoginUserDO loginUser;
            try {
                loginUser = LoginHelper.getLoginUser(tokenValue);
            } catch (Exception e) {
                log.debug("跳过无效token会话: {}", tokenValue);
                continue;
            }
            if (loginUser == null) {
                continue;
            }
            OnlineUserVo vo = new OnlineUserVo();
            vo.setTokenValue(tokenValue);
            vo.setUsername(loginUser.getUsername());
            vo.setName(loginUser.getName());
            vo.setUserTypeDm(loginUser.getUserTypeDm());
            vo.setUserTypeName(loginUser.getUserTypeName());
            vo.setLoginDeviceType(loginUser.getLoginDeviceType() == null ? null : loginUser.getLoginDeviceType().getDevice());
            vo.setLastLoginTime(loginUser.getLastLoginTime());
            list.add(vo);
        }
        return R.ok(list);
    }

    /**
     * 根据 token 会话踢人下线
     *
     * @description 与 kickoutUser 不同：按 token 精确踢掉某一个会话，
     * 不影响同账号在其他设备上的其他登录会话
     * @author 黄家力
     * @date 2026/12/12 10:30
     * @param tokenValue 会话 token
     * @return R<String>
     */
    @Override
    public R<String> kickoutByToken(String tokenValue) {
        LoginUserDO current = LoginHelper.getLoginUser();
        LoginUserDO target;
        try {
            target = LoginHelper.getLoginUser(tokenValue);
        } catch (Exception e) {
            return R.fail("该会话已下线");
        }
        if (target == null) {
            return R.fail("该会话已下线");
        }
        if (current.getUsername().equals(target.getUsername())) {
            return R.fail("不能踢当前用户");
        }
        if (current.getUserTypeDm() <= target.getUserTypeDm()) {
            return R.fail("您的权限不足");
        }
        StpUtil.kickoutByTokenValue(tokenValue);
        RedisUtils.setCacheObject(KeysEnum.KICKOUT_KEY.getKey()+target.getUsername(), target.getUsername(), Duration.ofMinutes(Constants.KICKOUT_WAITTIME));
        String logStr = "[" + DateUtils.getTime() + "]" + current.getUsername() + "将用户" + target.getUsername() + "的会话踢下线";
        LogUtil.eventLog(current, LogTypeEnum.SYSTEM.getType(), logStr, LogRateEnum.WARN.getRate());
        // 会话被踢但 SSE 连接仍在，直接推送通知被踢用户，前端收到后强制返回登录页
        messageService.publishMessage(
                List.of(target.getId()),
                PushPayloadDTO.of(
                        PushTypeEnum.MESSAGE,
                        PushSourceEnum.BACKEND,
                        target.getName() + MsgEnum.KICKOUT_MSG.getMsg(),
                        null
                )
        );
        log.info("用户 {} 的会话已被 {} 踢下线", target.getName(), current.getName());
        return R.ok("踢人下线成功");
    }
}