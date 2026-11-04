package com.example.common.security.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import com.example.common.core.utils.SpringUtils;
import com.example.common.security.config.handler.AllUrlHandler;
import com.example.common.security.config.properties.SecurityProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 权限安全配置
 */
@AutoConfiguration
@EnableConfigurationProperties(SecurityProperties.class)
@RequiredArgsConstructor
public class SecurityConfig implements WebMvcConfigurer {

    private final SecurityProperties securityProperties;

    /**
     * 注册sa-token的拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        AllUrlHandler allUrlHandler = SpringUtils.getBean(AllUrlHandler.class);
        // 注册路由拦截器，自定义验证规则
        registry.addInterceptor(new SaInterceptor(handler -> {
            // 登录验证 -- 排除多个路径
            SaRouter
                // 获取所有的
                .match(allUrlHandler.getUrls())
                // 排除白名单地址
                .notMatch(securityProperties.getExcludes())
                // 对未排除的路径进行检查
                .check(r -> StpUtil.checkLogin());
        })).addPathPatterns("/**");
    }

//    @Override
//    public void addInterceptors(InterceptorRegistry registry) {
//        // 注册路由拦截器，自定义验证规则
//        registry.addInterceptor(new SaInterceptor(handler -> {
//            // 登录验证 -- 排除多个路径
//            SaRouter
//                // 获取所有的
//                .match("/**")
//                // 对未排除的路径进行检查
//                .check(r -> StpUtil.checkLogin());
//        })).addPathPatterns("/**")
//        // 排除不需要拦截的路径
//        .excludePathPatterns(securityProperties.getExcludes());
//    }

//    @Override
//    public void addInterceptors(InterceptorRegistry registry) {
//        // 注册 Sa-Token 拦截器，校验规则为 StpUtil.checkLogin() 登录校验。
//        registry.addInterceptor(new SaInterceptor(handle -> StpUtil.checkLogin()))
//                .addPathPatterns("/**")
//                .excludePathPatterns(securityProperties.getExcludes());
//    }

}
