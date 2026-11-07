package com.example.systemApi.sms.service;

import com.example.common.core.domain.R;

public interface SmsService {

    /**
    *@Description 发送验证码
    *@param  phone
    *@author 黄家力
    *@date 2026/2/24 16:14
    *@return R<String>
    */
    R<String> sendCode(String phone);
}
