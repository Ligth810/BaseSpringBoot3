package com.example.captcha.controller;

import java.util.Map;
import com.example.captcha.service.LineCaptchaService;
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

@RestController
@RequestMapping("/lineCaptcha")
@Tag(name = "线段干扰验证码接口")
public class LineCaptchaController {

    @Autowired
    private LineCaptchaService lineCaptchaService;

    @PostMapping("/base64")
    @Operation(summary = "获取线段干扰验证码（Base64编码方式）")
    @Log(title = "线段干扰验证码接口", businessType= BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<Map<String, String>> getLineCaptchaBase64() {
        return lineCaptchaService.getLineCaptchaBase64();
    }

    @PostMapping("/stream")
    @Operation(summary = "获取线段干扰验证码（图片流方式）")
    @Log(title = "线段干扰验证码接口", businessType= BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public void getLineCaptchaStream(HttpServletResponse response) {
        lineCaptchaService.getLineCaptchaStream(response);
    }
}
