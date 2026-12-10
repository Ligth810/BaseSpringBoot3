package com.example.captcha.controller;

import com.example.captcha.service.CircleCaptchaService;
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
@RequestMapping("/circleCaptcha")
@Tag(name = "圆圈验证码接口")
public class CircleCaptchaController {

    @Autowired
    private CircleCaptchaService circleCaptchaService;

    @PostMapping("/base64")
    @Operation(summary = "获取圆圈验证码(base64编码)")
    @Log(title = "圆圈验证码接口", businessType= BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<Map<String, String>> getCircleCaptchaBase64() {
        return circleCaptchaService.getCircleCaptchaBase64();
    }

    @PostMapping("/stream")
    @Operation(summary = "获取圆圈验证码(图片流)")
    @Log(title = "圆圈验证码接口", businessType= BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public void getCircleCaptchaStream(HttpServletResponse response) {
        circleCaptchaService.getCircleCaptchaStream(response);
    }
}
