package com.example.common.security.config;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.filter.SaServletFilter;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import com.example.common.core.enums.CodeEnum;
import com.example.common.security.config.properties.SecurityProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 过滤器配置类
 */
@AutoConfiguration
@RequiredArgsConstructor
@EnableConfigurationProperties(SecurityProperties.class)
public class FilterConfig implements WebMvcConfigurer {

    private final SecurityProperties securityProperties;

    /**
     * 注册 Sa-Token 全局过滤器
     */
    @Bean
    public SaServletFilter saServletFilter() {
        return new SaServletFilter()
                .addInclude("/**")
                .addExclude(securityProperties.getExcludes())
                // 鉴权方法：每次访问进入
                .setAuth(obj -> {
                    // 登录校验 -- 拦截所有路由
                    SaRouter.match("/**")
//                            .notMatch(securityProperties.getExcludes())
                            //排除白名单地址
                            .check(r -> {
                                // 检查是否登录 是否有token
                                StpUtil.checkLogin();
                            });
                })
                .setError(e -> {
                    String msg = "尚未登录或登录信息已经过期，无法访问系统资源";
                    // 设置响应头
                    SaHolder.getResponse().setHeader("Content-Type", "application/json;charset=UTF-8");
                    return SaResult.error(msg).setCode(CodeEnum.authentication.getCode());
                });
//                .setError(e -> {
//                    //由于过滤器中抛出的异常不进入全局异常处理，所以你必须提供[异常处理函数]来处理[认证函数]里抛出的异常。
//                    String msg = "尚未登录或登录信息已经过期，无法访问系统资源";
//                    // 设置响应头
//                    SaHolder.getResponse().setHeader("Content-Type", "application/json;charset=UTF-8");
//                    // 使用封装的 JSON 工具类转换数据格式,e.getMessage()
//                    return JsonUtils.toJsonString(SaResult.error(msg).setCode(CodeEnum.authentication.getCode()));
//                });
    }
}