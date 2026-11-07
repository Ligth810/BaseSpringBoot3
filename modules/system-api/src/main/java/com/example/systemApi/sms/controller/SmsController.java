package com.example.systemApi.sms.controller;

import com.example.common.core.domain.R;
import com.example.systemApi.sms.SmsDto.SendCodeDto;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestBody;
import com.example.systemApi.sms.service.SmsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/sms")
@Tag(name = "短信服务")
public class SmsController {

    @Autowired
    private SmsService smsService;

    @PostMapping("/sendCode")
    @Operation(summary = "发送验证码")
    public R<String> sendVerificationCode(@Valid @RequestBody SendCodeDto dto) {
        return smsService.sendCode(dto.getPhone());
    }
}
