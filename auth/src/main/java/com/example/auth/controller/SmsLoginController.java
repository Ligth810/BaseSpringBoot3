package com.example.auth.controller;

import com.example.auth.dto.PhoneLoginDto;
import com.example.auth.service.SmsLoginService;
import com.example.common.core.domain.R;
import com.example.systemApi.sms.SmsDto.SendCodeDto;
import com.example.systemApi.sms.service.SmsService;
import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.log.enums.LogRateEnum;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/smsLogin")
@Tag(name = "短信登录",description = "短信登录")
public class SmsLoginController {

    @Autowired
    private SmsService smsService;

    @Autowired
    private SmsLoginService smsLoginService;

    @PostMapping("/sendCode")
    @Operation(summary = "发送验证码")
    @Log(title = "发送验证码", businessType = BusinessType.OTHER, logRate = LogRateEnum.INFO)
    public R<String> sendVerificationCode(@Valid @RequestBody SendCodeDto dto) {
        return smsService.sendCode(dto.getPhone());
    }

    @PostMapping("/login")
    @Operation(summary = "手机号登录")
    @Log(title = "手机号登录", businessType = BusinessType.LOGIN, logRate = LogRateEnum.INFO)
    public R<String> login(@Valid @RequestBody PhoneLoginDto dto) {
        return smsLoginService.login(dto);
    }
}