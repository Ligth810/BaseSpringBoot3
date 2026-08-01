package com.example.common.thread;

import com.example.common.utils.SpringUtils;
import org.springframework.boot.web.embedded.tomcat.TomcatProtocolHandlerCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.VirtualThreadTaskExecutor;
import org.springframework.core.task.support.TaskExecutorAdapter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

// 虚拟线程配置类,只要使用JDK21、25版本即可使用虚拟线程配置
@Configuration
public class VirtualThreadConfig {

    /**
     * 配置虚拟线程的 Tomcat 执行器（核心配置）
     * 使 HTTP 请求在虚拟线程中处理
     * 使用JDK21，并开启虚拟线程支持时，强烈建议使用此配置，非JDK21环境请注释掉此配置
     */
    @Bean
    public TomcatProtocolHandlerCustomizer<?> protocolHandlerVirtualThreadExecutorCustomizer() {
        if(SpringUtils.isVirtual()) {
            return protocolHandler -> {
                // 创建虚拟线程工厂
                ThreadFactory virtualThreadFactory = Thread.ofVirtual()
                        .name("vt-tomcat-", 0)  // 线程名前缀和计数器
                        .factory();

                // 配置 Tomcat 使用虚拟线程执行器
                protocolHandler.setExecutor(Executors.newThreadPerTaskExecutor(virtualThreadFactory));
            };
        }
        return null;
    }

    @Bean(name = "taskExecutorOfThreadFactory")
    public TaskExecutor taskExecutorOfThreadFactory() {
        if(SpringUtils.isVirtual()) {
            // 创建虚拟线程工厂
            ThreadFactory virtualThreadFactory = Thread.ofVirtual()
                    .name("vt-async-", 0)
                    .factory();
            // 创建基于虚拟线程的任务执行器
            return new TaskExecutorAdapter(Executors.newThreadPerTaskExecutor(virtualThreadFactory));
        }
        return null;
    }

    @Bean
    public ThreadFactory virtualThreadFactory() {
        if(SpringUtils.isVirtual()) {
            return Thread.ofVirtual()
                    .name("pool-vt-", 0)
                    .factory();
            }
        return null;
    }

    @Bean
    public TaskExecutor virtualThreadExecutors() {
        if(SpringUtils.isVirtual()) {
            return new TaskExecutorAdapter(Executors.newVirtualThreadPerTaskExecutor());
        }
        return null;
    }

    @Bean
    public ExecutorService virtualThreadExecutorService() {
        if(SpringUtils.isVirtual()) {
            return Executors.newVirtualThreadPerTaskExecutor();
        }
        return null;
    }

    @Bean
    public VirtualThreadTaskExecutor virtualThreadTaskExecutor() {
        if(SpringUtils.isVirtual()) {
            return new VirtualThreadTaskExecutor("virtual-task-");
        }
        return null;
    }
}
