package com.example.captcha.controller;

import com.example.captcha.service.MathCaptchaService;
import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.log.enums.LogRateEnum;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mathcaptcha")
@Tag(name = "加减法验证码")
public class MathCaptchaController {

    @Autowired
    private MathCaptchaService mathCaptchaService;

    @PostMapping("/getMathjia")
    @Operation(summary = "获取加减法验证码")
    @Log(title = "加减法验证码", businessType= BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public void getMathjia(HttpServletResponse response) {
        mathCaptchaService.getMathjia(response);
    }

    @PostMapping("/getMathcheng")
    @Operation(summary = "获取乘法验证码（9以内）")
    @Log(title = "加减法验证码", businessType= BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public void getMathcheng(HttpServletResponse response) {
        mathCaptchaService.getMathcheng(response);
    }
}
