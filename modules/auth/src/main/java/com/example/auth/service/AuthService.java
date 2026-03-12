package com.example.auth.service;

import com.example.auth.pojo.dto.user.PasswordLoginDto;
import com.example.common.domain.R;

public interface AuthService {

    /**
     * @description 用户登录（带验证码）
     * @author 黄家力
     * @date 2025/12/29 下午9:15
     * @param dto
     */
    R<String> login(PasswordLoginDto dto);

    /**
     * @description 用户登录（简单模式，无验证码）
     * @author 黄家力
     * @date 2026/3/11
     * @param username 用户名
     * @param password 密码
     */
    R<String> simpleLogin(String username, String password);
}