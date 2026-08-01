package com.example.common.thread;

import com.example.common.utils.SpringUtils;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.VirtualThreadTaskExecutor;
import org.springframework.core.task.support.TaskExecutorAdapter;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

public class VirtualThreadUtils {

    public static TaskExecutor taskExecutorOfThreadFactory() {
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

    public static ThreadFactory virtualThreadFactory() {
        if(SpringUtils.isVirtual()) {
            return Thread.ofVirtual()
                    .name("pool-vt-", 0)
                    .factory();
        }
        return null;
    }

    public static TaskExecutor virtualThreadExecutors() {
        if(SpringUtils.isVirtual()) {
            return new TaskExecutorAdapter(Executors.newVirtualThreadPerTaskExecutor());
        }
        return null;
    }

    public static ExecutorService virtualThreadExecutorService() {
        if(SpringUtils.isVirtual()) {
            return Executors.newVirtualThreadPerTaskExecutor();
        }
        return null;
    }

    public static VirtualThreadTaskExecutor virtualThreadTaskExecutor() {
        if(SpringUtils.isVirtual()) {
            return new VirtualThreadTaskExecutor("virtual-task-");
        }
        return null;
    }
}
