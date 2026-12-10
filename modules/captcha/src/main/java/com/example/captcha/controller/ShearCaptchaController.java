package com.example.captcha.controller;

import com.example.captcha.service.ShearCaptchaService;
import com.example.common.core.domain.R;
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
import java.util.Map;

@RestController
@RequestMapping("/shearCaptcha")
@Tag(name = "扭曲干扰验证码")
public class ShearCaptchaController {

    @Autowired
    private ShearCaptchaService shearCaptchaService;

    @PostMapping("/base64")
    @Operation(summary = "获取扭曲干扰验证码（Base64编码方式）")
    @Log(title = "扭曲干扰验证码", businessType= BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<Map<String, String>> getShearCaptchaBase64() {
        return shearCaptchaService.getShearCaptchaBase64();
    }

    @PostMapping("/stream")
    @Operation(summary = "获取扭曲干扰验证码（图片流方式）")
    @Log(title = "扭曲干扰验证码", businessType= BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public void getShearCaptchaStream(HttpServletResponse response) {
        shearCaptchaService.getShearCaptchaStream(response);
    }
}
