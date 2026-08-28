package com.example.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.domain.R;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.common.saToken.domain.LoginUserDO;
import com.example.user.pojo.Do.UserDo;
import com.example.user.pojo.dto.user.SelectUserListDto;
import com.example.user.pojo.dto.user.UpdateInfoDto;
import com.example.user.pojo.dto.user.UserRegisterDto;
import com.example.user.pojo.vo.user.GetUserByIdVo;
import java.util.List;

public interface UserService {

    /**
     * @description 注册
     * @author 黄家力
     * @date 2025/12/28 下午8:56
     * @param dto
     * @return R<String>
     */
    R<String> register(UserRegisterDto dto);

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
     * @param pageParam, dto
     * @return Page<UserDo>
     */
     Page<UserDo> selectUserList(PageParam pageParam, SelectUserListDto dto);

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
     * @return R<List<UserDo>>
     */
    R<List<UserDo>> getUserListFromRedis();

    /**
     * @description 根据id获取用户信息
     * @author 黄家力
     * @date 2025/12/28 下午8:56
     * @param id
     * @return R<UserDo>
     */
    R<UserDo> getUserByIdFromRedis(String id);

    /**
     * @description 更新用户信息
     * @author 黄家力
     * @date 2025/12/28 下午8:57
     * @param dto
     * @return R<String>
     */
    R<String> updateUserInfo(UpdateInfoDto dto);
}