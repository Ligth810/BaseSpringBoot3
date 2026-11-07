package com.example.systemApi.captcha.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.example.systemApi.captcha.service.CaptchaService;
import com.example.common.core.domain.R;
import com.example.common.ratelimiter.annotation.RateLimiter;
import com.example.common.ratelimiter.enums.LimitType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@SaIgnore
@Validated
@RestController
@Tag(name = "综合验证码接口")
@RequestMapping("/captchaPlus")
public class CaptchaController {

    @Autowired
    private CaptchaService captchaService;

    @GetMapping("/email/code")
    @Operation(summary = "邮箱验证码")
    @RateLimiter(key = "#email", time = 60, count = 1)
    public R<Void> emailCode(@NotBlank(message = "{user.email.not.blank}") String email) {
        return captchaService.emailCode(email);
    }

    @PostMapping("/picCode")
    @Operation(summary = "图形验证码")
    @RateLimiter(time = 60, count = 10, limitType = LimitType.IP)
    public R<Map<String, String>> getCode() {
        return captchaService.generateCaptcha();
    }

    @PostMapping(value = "/picCodeStream")
    @Operation(summary = "图形验证码(流式)")
    @RateLimiter(time = 10, count = 1, limitType = LimitType.IP)
    public void getCodeStream(HttpServletResponse response) {
        captchaService.picCodeStream(response);
    }
}
