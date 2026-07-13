package com.example.user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.domain.R;
import com.example.common.enums.MsgEnum;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.common.saToken.domain.LoginUserDO;
import com.example.common.saToken.utils.LoginHelper;
import com.example.common.utils.BeanCopyUtils;
import com.example.user.mapper.UserMapper;
import com.example.user.pojo.Do.UserDo;
import com.example.user.pojo.dto.user.SelectUserListDto;
import com.example.user.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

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
            return R.fail("两次输入的新密码不一致");
        }
        // 从Sa-Token获取登录用户ID
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        UserDo user = new UserDo();
        BeanCopyUtils.copy(loginUser,user);
        // 验证旧密码
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            return R.fail("原密码错误");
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
}