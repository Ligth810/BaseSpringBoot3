package com.example.common.core.config;

import com.example.common.core.config.properties.DeepSeekProperties;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableConfigurationProperties(com.example.common.core.config.properties.DeepSeekProperties.class)
public class WebClientConfig {

    @Bean
    @Qualifier("locationWebClient")
    public WebClient locationWebClient() {
        return WebClient.builder()
                .baseUrl("https://lbs.qq.com/")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .exchangeStrategies(
                        ExchangeStrategies.builder()
                                .codecs(configurer -> configurer
                                        .defaultCodecs()
                                        .maxInMemorySize(8 * 1024 * 1024)) // 设置最大内存限制为8MB
                                .build())
                .clientConnector(new ReactorClientHttpConnector(
                        HttpClient.create()
                                .responseTimeout(Duration.ofSeconds(20)) // 响应超时
                ))
                .build();
    }

    @Bean
    @Qualifier("pythonWebClient")
    public WebClient pythonWebClient() {
        return WebClient.builder()
                .baseUrl("http://localhost:8000")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .exchangeStrategies(
                        ExchangeStrategies.builder()
                                .codecs(configurer -> configurer
                                        .defaultCodecs()
                                        .maxInMemorySize(8 * 1024 * 1024)) // 设置最大内存限制为8MB
                                .build())
                .clientConnector(new ReactorClientHttpConnector(
                        HttpClient.create()
                                .responseTimeout(Duration.ofSeconds(20)) // 响应超时
                ))
                .build();
    }

    @Bean
    @Qualifier("deepseekWebClient")
    public WebClient deepseekWebClient(DeepSeekProperties deepSeekProperties) {
        ConnectionProvider connectionProvider = ConnectionProvider.builder("deepseek-connection-pool")
                .maxConnections(50)
                .pendingAcquireTimeout(Duration.ofSeconds(60))
                .maxIdleTime(Duration.ofMinutes(10))
                .maxLifeTime(Duration.ofMinutes(30))
                .lifo()
                .build();

        HttpClient httpClient = HttpClient.create(connectionProvider)
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 30000)
                .responseTimeout(Duration.ofMinutes(10))
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(10, TimeUnit.MINUTES))
                        .addHandlerLast(new WriteTimeoutHandler(10, TimeUnit.MINUTES))
                )
                .keepAlive(true);

        return WebClient.builder()
                .baseUrl(deepSeekProperties.getBaseUrl())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .codecs(configurer -> configurer.defaultCodecs()
                        .maxInMemorySize(8 * 1024 * 1024))
//                // 添加请求日志记录功能
//                .filter(ExchangeFilterFunction.ofRequestProcessor(
//                        clientRequest -> {
//                            log.debug("Request: {} {}",
//                                    clientRequest.method(),
//                                    clientRequest.url());
//                            return Mono.just(clientRequest);
//                        }
//                ))
//                // 添加响应日志记录功能
//                .filter(ExchangeFilterFunction.ofResponseProcessor(
//                        clientResponse -> {
//                            log.debug("Response status: {}",
//                                    clientResponse.statusCode());
//                            return Mono.just(clientResponse);
//                        }
//                ))
                .build();
    }
}