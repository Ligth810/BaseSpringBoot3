package com.example.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.domain.R;
import com.example.common.domain.Result;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.user.pojo.Do.UserDo;
import com.example.user.pojo.dto.user.SelectUserListDto;

public interface UserService {

    /**
     * @description 登出
     * @author 黄家力
     * @date 2025/12/29 下午9:17
     * @param  token
     */
    R<String> logout(String token);

    /**
     * @description 获取用户信息
     * @author 黄家力
     * @date 2025/12/29 下午9:18
     * @param token
     * @return Result<User>
     */
    R<UserDo> getUserInfo();

    /**
     * @description 修改用户密码
     * @author 黄家力
     * @date 2025/12/29 下午9:19
     * @param oldPassword, newPassword, confirmPassword, token
     */
    Result<String> updatePassword(String oldPassword, String newPassword, String confirmPassword);

    /**
     * @description 查询用户列表
     * @author 黄家力
     * @date 2026/3/10 10:41
     * @param
     * @return
     */
     Page<UserDo> selectUserList(PageParam pageParam, SelectUserListDto dto);
}