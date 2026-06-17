package com.example.user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.domain.R;
import com.example.common.domain.Result;
import com.example.common.enums.MsgEnum;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.common.saToken.domain.LoginUserDo;
import com.example.user.mapper.UserMapper;
import com.example.user.pojo.Do.UserDo;
import com.example.user.pojo.dto.user.SelectUserListDto;
import com.example.user.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Override
    public R<String> logout(String token) {
        LoginUserDo user = (LoginUserDo) StpUtil.getTokenSession().get("user");//saToken获取登录用户信息的方式
        String username = user.getUsername();
        // Sa-Token 登出
        StpUtil.logout();
        return R.ok(MsgEnum.LOGOUT_SUCCESS.getMsg(),user);
    }

    @Override
    public R<UserDo> getUserInfo() {
        try {
        // 使用Sa-Token获取登录用户ID
        Object loginId = StpUtil.getLoginId();
        if (loginId == null) {
            return R.fail(MsgEnum.NOLOGIN_ERROR.getMsg());
        }

        Integer userId = Integer.valueOf(loginId.toString());
        UserDo user = userMapper.selectById(userId);

        // 清除敏感信息
        user.setPassword(null);
        return R.ok(user);
        } catch (Exception e) {
            e.printStackTrace();
            return R.fail("获取用户信息失败");
        }
    }

    @Override
    public Result<String> updatePassword(String oldPassword, String newPassword, String confirmPassword) {
        // 使用Sa-Token验证登录状态（不再依赖传入的token参数）
        if (!StpUtil.isLogin()) {
            return Result.error(MsgEnum.NOLOGIN_ERROR.getMsg());
        }
        // 验证新密码是否一致
        if (!newPassword.equals(confirmPassword)) {
            return Result.error("两次输入的新密码不一致");
        }
        // 从Sa-Token获取登录用户ID
        Object loginId = StpUtil.getLoginId();
        if (loginId == null) {
            return Result.error(MsgEnum.NOLOGIN_ERROR.getMsg());
        }
        // 根据登录ID查询用户
        UserDo user = userMapper.selectById(Integer.valueOf(loginId.toString()));
        if (user == null) {
            return Result.error(MsgEnum.NOUSER_ERROR.getMsg());
        }
        // 验证旧密码
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            return Result.error("原密码错误");
        }

        // 更新密码
        user.setPassword(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
        user.setUpdateTime(new Date());
        userMapper.updateById(user);
        // 密码修改成功后，使当前token失效（登出当前用户）
        StpUtil.logout();
        return Result.success(MsgEnum.UPDATEPASSWORD_SUCCESS.getMsg());
    }

    @Override
    public Page<UserDo> selectUserList(PageParam pageParam, SelectUserListDto dto) {
        if(pageParam == null){
            List<UserDo> list = userMapper.selectList();
            Page<UserDo> page = new Page<>();
            page.setRecords(list);
            return page;
        }
        return userMapper.selectUserList(pageParam.build(),dto);
    }
}