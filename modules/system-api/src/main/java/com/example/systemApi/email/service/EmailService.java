package com.example.systemApi.email.service;

import com.example.common.core.domain.R;
import com.example.systemApi.email.EmailDto.SendEmailCodeDto;

/**
 * 邮件验证码服务接口
 */
public interface EmailService {

    /**
     * 发送验证码邮件
     * @param dto 发送请求参数
     * @return 发送结果
     */
    R<String> sendVerificationCode(SendEmailCodeDto dto);

    /**
     * 验证邮箱验证码
     * @param email 邮箱地址
     * @param code 验证码
     * @param businessType 业务类型
     * @return 验证结果
     */
    R<String> verifyCode(String email, String code, String businessType);

    /**
     * 检查验证码是否存在
     * @param email 邮箱地址
     * @param businessType 业务类型
     * @return 是否存在
     */
    boolean checkCodeExists(String email, String businessType);
}