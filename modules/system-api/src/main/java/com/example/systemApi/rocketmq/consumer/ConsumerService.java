package com.example.systemApi.rocketmq.consumer;

import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.MessageModel;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

/**
 * RocketMQ 消费者服务
 * 注解说明：
 * - consumerGroup：消费者组名，必须唯一
 * - topic：监听的主题名
 * - selectorExpression：标签表达式，* 表示所有标签，也可指定具体标签（如 demo-tag）
 * - messageModel：消息模式，CLUSTERING（集群模式）/BROADCASTING（广播模式），默认集群模式
 * - consumeMode：消费模式，CONCURRENTLY（并发消费）/ORDERLY（顺序消费），默认并发消费
 */
@Component
@RocketMQMessageListener(
        consumerGroup = "consumer_group",
        topic = "demo-topic",
        selectorExpression = "*", // 监听所有标签, 也可指定具体标签, 如 "demo-tag",生产环境下应该只能监听自己需要的标签，避免消息的乱序消费
        messageModel = MessageModel.CLUSTERING,
        consumeMode = ConsumeMode.CONCURRENTLY
)
public class ConsumerService implements RocketMQListener<String> {

    /**
     * 消息消费逻辑
     * @param message 消息内容
     */
    @Override
    public void onMessage(String message) {
        System.out.println("接收到消息: " + message);
        // 处理消息的业务逻辑
        processMessage(message);
    }

    private void processMessage(String message) {
        // 消息处理逻辑
        System.out.println("处理消息中...");
    }
}