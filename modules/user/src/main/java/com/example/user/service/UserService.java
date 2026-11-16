package com.example.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.domain.R;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.common.satoken.domain.LoginUserDO;
import com.example.user.entity.UserEntity;
import com.example.user.bo.user.SelectUserListBo;
import com.example.user.bo.user.UpdateInfoBo;
import com.example.user.bo.user.UserRegisterBo;
import com.example.user.vo.user.GetUserByIdVo;
import java.util.List;

public interface UserService {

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
     * @description 禁用用户
     * @author 黄家力
     * @date 2026/1/16 上午12:09
     * @param id
     * @return Result<String>
     */
    R<String> disableUser(String id);

    /**
     * @description 取消禁用用户
     * @author 黄家力
     * @date 2026/1/16 上午12:09
     * @param id
     * @return Result<String>
     */
    R<String> cancelDisableUser(String id);

    /**
     * @description 修改用户密码
     * @author 黄家力
     * @date 2025/12/29 下午9:19
     * @param oldPassword, newPassword, confirmPassword, token
     */
    R<String> updatePassword(String oldPassword, String newPassword, String confirmPassword);

    /**
     * @description 查询用户列表
     * @author 黄家力
     * @date 2026/3/10 10:41
     * @param pageParam, bo
     * @return Page<UserEntity>
     */
     Page<UserEntity> selectUserList(PageParam pageParam, SelectUserListBo bo);

    /**
     * @description 根据id查询用户信息
     * @author 黄家力
     * @date 2026/8/7 22:47
     * @param id
     * @return R<GetUserByIdVo>
     */
    R<GetUserByIdVo> getUserById(String id);

    /**
     * @description 添加用户到redis
     * @author 黄家力
     * @date 2025/12/28 下午8:56
     * @return R<String>
     */
    R<String> addUserToRedis();

    /**
     * @description 从redis获取用户列表
     * @author 黄家力
     * @date 2025/12/28 下午8:56
     * @return R<List<UserEntity>>
     */
    R<List<UserEntity>> getUserListFromRedis();

    /**
     * @description 根据id获取用户信息
     * @author 黄家力
     * @date 2025/12/28 下午8:56
     * @param id
     * @return R<UserEntity>
     */
    R<UserEntity> getUserByIdFromRedis(String id);

    /**
     * @description 更新用户信息
     * @author 黄家力
     * @date 2025/12/28 下午8:57
     * @param bo
     * @return R<String>
     */
    R<String> updateUserInfo(UpdateInfoBo bo);
}