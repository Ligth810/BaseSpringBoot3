package com.example.auth.service;

import com.example.auth.dto.PhoneLoginDto;
import com.example.common.core.domain.R;

public interface SmsLoginService {

    /**
     *@Description 手机号登录
     *@param  dto
     *@author 黄家力
     *@date 2026/2/24 16:14
     *@return Result<String>
     */
    R<String> login(PhoneLoginDto dto);
}