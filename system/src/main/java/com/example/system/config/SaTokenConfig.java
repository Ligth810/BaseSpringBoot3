package com.example.system.config;

import cn.dev33.satoken.filter.SaServletFilter;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import com.example.common.enums.CodeEnum;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 配置类
 */
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    /**
     * 注册 Sa-Token 全局过滤器
     */
    @Bean
    public SaServletFilter saServletFilter() {
        return new SaServletFilter()
                .addInclude("/**")
                .addExclude("/passwordLogin/**",
                        "/smsLogin/**",
                        "/user/register",
                        "/user/**",
                        "/circleCaptcha/*",
                        "/lineCaptcha/*",
                        "/shearCaptcha/*",
                        "/captcha/**",
                        "/swagger-ui.html",
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/webjars/**",
                        "/doc.html",
                        "/swagger-resources/**",
                        "/v2/api-docs/**",
                        "/api/**",
                        "/email/**",
                        "/deepseek/**",
                        "/favicon.ico",
                        "/index.html")
                // 鉴权方法：每次访问进入
                .setAuth(obj -> {
                    // 登录校验 -- 拦截所有路由
                    SaRouter.match("/**")
                            //排除白名单地址
                            .check(r -> {
                                // 检查是否登录 是否有token
                                StpUtil.checkLogin();
                            });
                })
                .setError(e -> {
                    String msg = "尚未登录或登录信息已经过期，无法访问系统资源";
                    return SaResult.error(msg).setCode(CodeEnum.authentication.getCode());
                });
    }
}