package com.example.user.consumer;

import com.alibaba.fastjson.JSON;
import com.example.user.mapper.UserMapper;
import com.example.user.entity.UserEntity;
import jakarta.annotation.Resource;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.MessageModel;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;
import java.util.Map;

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
        consumerGroup = "consumer_group_jy",
        topic = "jy-topic",
        selectorExpression = "jy-tag",
        messageModel = MessageModel.CLUSTERING,
        consumeMode = ConsumeMode.CONCURRENTLY
)
public class JYUserConsumerService implements RocketMQListener<String> {

    @Resource
    private UserMapper userMapper;

    @Override
    public void onMessage(String message) {
        try {
            // 解析消息体
            Map<String, String> payload = JSON.parseObject(message, Map.class);
            handleDisableUser(payload);
        } catch (Exception e) {
            System.err.println("消费消息失败: " + e.getMessage());
        }
    }

    private void handleDisableUser(Map<String, String> payload){
        UserEntity user = JSON.parseObject(JSON.toJSONString(payload), UserEntity.class);
        // 执行禁用
        user.setDisable(1L);
        userMapper.updateById(user);
    }
}