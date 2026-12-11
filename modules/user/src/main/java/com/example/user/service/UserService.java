package com.example.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.domain.R;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.common.satoken.domain.LoginUserDO;
import com.example.user.bo.user.*;
import com.example.user.vo.user.GetUserListVo;
import com.example.user.vo.user.GetUserByIdVo;
import com.example.user.vo.user.OnlineUserVo;
import java.util.List;

public interface UserService {

    /**
     * @description 获取用户列表
     * @author 黄家力
     * @date 2026/1/1 上午1:03
     * @param bo
     * @return vo
     */
    Page<GetUserListVo> getUserList(GetUserListBo bo);

    /**
     * @description 获取用户回收站列表
     * @author 黄家力
     * @date 2026/3/30 下午1:45
     * @param bo
     * @return GetUserListVo
     */
    Page<GetUserListVo> getUserRecycleList(GetUserListBo bo);

    /**
     * @description 注册
     * @author 黄家力
     * @date 2025/12/28 下午8:56
     * @param bo
     * @return R<String>
     */
    R<String> register(UserRegisterBo bo);

    /**
     * @description 获取用户信息
     * @author 黄家力
     * @date 2025/12/29 下午9:18
     * @return R<LoginUserDO>
     */
    R<LoginUserDO> getUserInfo();

    /**
     * @description 修改用户密码
     * @author 黄家力
     * @date 2025/12/29 下午9:19
     * @param oldPassword, newPassword, confirmPassword, token
     */
    R<String> updatePassword(String oldPassword, String newPassword, String confirmPassword);

    /**
     * @description 根据id查询用户信息
     * @author 黄家力
     * @date 2026/8/7 22:47
     * @param id
     * @return R<GetUserByIdVo>
     */
    R<GetUserByIdVo> getUserById(Long id);

    /**
     * @description 更新用户信息
     * @author 黄家力
     * @date 2025/12/28 下午8:57
     * @param bo
     * @return R<String>
     */
    R<String> updateUserInfo(UpdateInfoBo bo);

    /**
     * @description 超级管理员删除用户
     * @author 黄家力
     * @date 2025/12/28 下午10:22
     * @param id
     * @return R<String>
     */
    R<String> deleteUserByAdmin(String id);

    /**
     * @description 超级管理员恢复用户
     * @author 黄家力
     * @date 2026/3/30 下午1:27
     * @param  id
     * @return R<String>
     */
    R<String> recoverUserByAdmin(String id);

    /**
     * @description 管理员删除用户
     * @author 黄家力
     * @date 2026/3/30 下午12:34
     * @param  id
     * @return  R<String>
     */
    R<String> deleteUser(String id);

    /**
     * @description 超级管理员批量删除用户
     * @author 黄家力
     * @date 2025/12/28 下午10:22
     * @param ids 用户id集合
     * @return R<String>
     */
    R<String> deleteUsersByAdmin(List<String> ids);

    /**
     * @description 超级管理员批量恢复用户
     * @author 黄家力
     * @date 2026/3/30 下午1:27
     * @param ids 用户id集合
     * @return R<String>
     */
    R<String> recoverUsersByAdmin(List<String> ids);

    /**
     * @description 管理员批量删除用户
     * @author 黄家力
     * @date 2026/3/30 下午12:34
     * @param ids 用户id集合
     * @return R<String>
     */
    R<String> deleteUsers(List<String> ids);

    /**
     * @description 修改头像
     * @author 黄家力
     * @date 2025/12/28 下午11:38
     * @param avatarUrl
     * @return void
     */
    void updateAvatar(String avatarUrl);

    /**
     * @description 超级管理员设置系统管理员
     * @author 黄家力
     * @date 2026/1/1 上午2:31
     * @param id
     * @return R<String>
     */
    R<String> addSystemAdmin(String id);

    /**
     * @description 超级管理员撤销系统管理员
     * @author 黄家力
     * @date 2026/1/1 上午2:31
     * @return R<String>
     */
    R<String> removeSystemAdmin(String id);

    /**
     * @description 清除登录时间限制
     * @author 黄家力
     * @date 2026/1/8 下午7:00
     * @param username 用户名
     * @return R<String>
     */
    R<String> resetLoginFailure(String username);

    /**
     * @description 管理员添加用户
     * @author 黄家力
     * @date 2026/1/8 下午8:30
     * @param bo
     * @return R<String>
     */
    R<String> addUser(AddUserBo bo);

    /**
     * @description 管理员重置用户密码
     * @author 黄家力
     * @date 2026/1/10 下午3:10
     * @param  username
     * @return  R<String>
     */
    R<String> resetUserPassword(String username);

    /**
     * @description 禁用用户
     * @author 黄家力
     * @date 2026/1/16 上午12:09
     * @param id
     * @return R<String>
     */
    R<String> disableUser(Long id);

    /**
     * @description 取消禁用用户
     * @author 黄家力
     * @date 2026/1/16 上午12:09
     * @param id
     * @return R<String>
     */
    R<String> cancelDisableUser(Long id);

    /**
     * @description 密码注销账号
     * @author 黄家力
     * @date 2026/8/19 14:37
     * @param password, captcha, captchaKey, token
     * @return R<String>
     */
    R<String> deleteByPassword(String password, String captcha, String captchaKey, String token);

    /**
     * @description 短信注销账号
     * @author 黄家力
     * @date 2026/8/19 14:37
     * @param code, token
     * @return R<String>
     */
    R<String> deleteByPhone(String phone, String code, String token);

    /**
     * 修改邮箱
     * @param email 邮箱地址
     * code 验证码
     * @return R<String>
     */
    R<String> changeEmail(String email, String code);

    /**
     * @description 解绑邮箱
     * @author 黄家力
     * @date 2026/2/25 上午8:53
     * @param  email, code
     * @return R<String>
     */
    R<String> deleteEmail(String email, String code);

    /**
     * @description 重置密码
     * @author 黄家力
     * @date 2026/3/25 下午3:07
     * @param bo
     * @return R<String>
     */
    R<String> emailResetPassword(EmailResetPasswordBo bo);

    /**
     * @description 绑定手机号
     * @author 黄家力
     * @date 2026/2/25 上午9:05
     * @param  bo
     * @return R<String>
     */
    R<String> bindPhone(BindPhoneBo bo);

    /**
     * @description 解绑手机号
     * @author 黄家力
     * @date 2026/2/25 上午9:32
     * @param  bo
     * @return R<String>
     */
    R<String> unbindPhone(UnbindPhoneBo bo);

    /**
     * @description 重置密码
     * @author 黄家力
     * @date 2026/3/25 下午3:07
     * @param  bo
     * @return R<String>
     */
    R<String> phoneResetPassword(PhoneResetPasswordBo bo);

    /**
     * @description 踢人下线
     * @author 黄家力
     * @date 2026/12/11 14:37
     * @param username 用户名
     * @return R<String>
     */
    R<String> kickoutUser(String username);

    /**
     * 获取在线用户列表（按 token 会话维度，同一账号多端登录会出现多行）
     *
     * @return R<List<OnlineUserVo>>
     */
    R<List<OnlineUserVo>> getOnlineUserList();

    /**
     * 根据 token 会话踢人下线
     *
     * @param tokenValue 会话 token
     * @return R<String>
     */
    R<String> kickoutByToken(String tokenValue);
}