package com.example.common.thread.utils;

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
        // 创建虚拟线程工厂
        ThreadFactory virtualThreadFactory = Thread.ofVirtual()
                .name("vt-async-", 0)
                .factory();
        log.info("正在使用虚拟线程执行异步任务");
        // 创建基于虚拟线程的任务执行器
        return new TaskExecutorAdapter(Executors.newThreadPerTaskExecutor(virtualThreadFactory));
    }

    public static TaskExecutor virtualThreadExecutors() {
        log.info("正在使用虚拟线程执行异步任务");
        return new TaskExecutorAdapter(Executors.newVirtualThreadPerTaskExecutor());
    }

    public static ExecutorService virtualThreadExecutorService() {
        log.info("正在使用虚拟线程执行异步任务");
        return Executors.newVirtualThreadPerTaskExecutor();
    }

    public static VirtualThreadTaskExecutor virtualThreadTaskExecutor() {
        log.info("正在使用虚拟线程执行异步任务");
        return new VirtualThreadTaskExecutor("virtual-task-");
    }
}
