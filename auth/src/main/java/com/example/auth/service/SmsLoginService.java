package com.example.auth.service;

import com.example.auth.dto.PhoneLoginDto;
import com.example.common.domain.R;

public interface SmsLoginService {

    /**
     *@Description 发送验证码
     *@param  phone
     *@author 黄家力
     *@date 2026/2/24 16:14
     *@return R<String>
     */
    R<String> sendCode(String phone);

    /**
     *@Description 手机号登录
     *@param  dto
     *@author 黄家力
     *@date 2026/2/24 16:14
     *@return Result<String>
     */
    R<String> login(PhoneLoginDto dto);
}