package com.example.common.saToken.config;

import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.dao.SaTokenDaoForRedisson;
import cn.dev33.satoken.jwt.StpLogicJwtForSimple;
import cn.dev33.satoken.stp.StpLogic;
import com.example.common.saToken.core.dao.PlusSaTokenDao;
import org.redisson.api.RedissonClient;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;

/**
 * Sa-Token 配置
 *
 */
@Configuration
public class SaTokenConfiguration {

    // Sa-Token 整合 jwt (Simple 简单模式)
    @Bean
    public StpLogic getStpLogicJwt() {
        return new StpLogicJwtForSimple();
    }

    // Sa-Token 整合 redisson
    @Bean
    public SaTokenDao getSaTokenDaoForRedisson(RedissonClient redissonClient) {
        return new SaTokenDaoForRedisson(redissonClient);
    }

    //自定义dao层存储
    @Bean
    public SaTokenDao saTokenDao() {
        return new PlusSaTokenDao();
    }
}
