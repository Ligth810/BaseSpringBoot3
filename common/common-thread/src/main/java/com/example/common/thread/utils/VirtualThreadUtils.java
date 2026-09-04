package com.example.common.thread.utils;

import com.example.common.core.utils.SpringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.VirtualThreadTaskExecutor;
import org.springframework.core.task.support.TaskExecutorAdapter;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

@Slf4j
public class VirtualThreadUtils {

    public static TaskExecutor taskExecutorOfThreadFactory() {
        if(SpringUtils.isVirtual()) {
            // 创建虚拟线程工厂
            ThreadFactory virtualThreadFactory = Thread.ofVirtual()
                    .name("vt-async-", 0)
                    .factory();
            log.info("正在使用虚拟线程执行异步任务");
            // 创建基于虚拟线程的任务执行器
            return new TaskExecutorAdapter(Executors.newThreadPerTaskExecutor(virtualThreadFactory));
        }
        log.error("当前环境不支持虚拟线程，请打开虚拟线程配置");
        return null;
    }

    public static ThreadFactory virtualThreadFactory() {
        if(SpringUtils.isVirtual()) {
            log.info("正在使用虚拟线程执行异步任务");
            return Thread.ofVirtual()
                    .name("pool-vt-", 0)
                    .factory();
        }
        log.error("当前环境不支持虚拟线程，请打开虚拟线程配置");
        return null;
    }

    public static TaskExecutor virtualThreadExecutors() {
        if(SpringUtils.isVirtual()) {
            log.info("正在使用虚拟线程执行异步任务");
            return new TaskExecutorAdapter(Executors.newVirtualThreadPerTaskExecutor());
        }
        log.error("当前环境不支持虚拟线程，请打开虚拟线程配置");
        return null;
    }

    public static ExecutorService virtualThreadExecutorService() {
        if(SpringUtils.isVirtual()) {
            log.info("正在使用虚拟线程执行异步任务");
            return Executors.newVirtualThreadPerTaskExecutor();
        }
        log.error("当前环境不支持虚拟线程，请打开虚拟线程配置");
        return null;
    }

    public static VirtualThreadTaskExecutor virtualThreadTaskExecutor() {
        if(SpringUtils.isVirtual()) {
            log.info("正在使用虚拟线程执行异步任务");
            return new VirtualThreadTaskExecutor("virtual-task-");
        }
        log.error("当前环境不支持虚拟线程，请打开虚拟线程配置");
        return null;
    }
}
