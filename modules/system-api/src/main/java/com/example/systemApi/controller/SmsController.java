package com.example.systemApi.controller;

import com.example.common.core.domain.R;
import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.log.enums.LogRateEnum;
import com.example.systemApi.bo.sms.SendCodeBo;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestBody;
import com.example.systemApi.service.SmsService;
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
    @Log(title = "短信服务", businessType = BusinessType.SMS,logRate= LogRateEnum.INFO)
    public R<String> sendVerificationCode(@Valid @RequestBody SendCodeBo bo) {
        return smsService.sendCode(bo.getPhone());
    }
}
