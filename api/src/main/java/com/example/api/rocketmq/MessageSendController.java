package com.example.api.rocketmq;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.apache.rocketmq.client.producer.SendResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 消息发送测试控制器
 */
@RestController
@RequestMapping("/message")
@Tag(name = "RocketMQ消息发送测试接口")
public class MessageSendController {

    @Resource
    private RocketMQProducerService rocketMQProducerService;

    // 测试同步发送
    @PostMapping("/sync/send")
    @Operation(summary = "同步发送消息", description = "同步发送消息到指定主题")
    public String sendSyncMessage(@RequestParam String msg) {
        // 主题名：demo-topic，标签：demo-tag（标签用于消息过滤）
        String topic = "demo-topic:demo-tag";
        SendResult sendResult = rocketMQProducerService.sendSyncMessage(topic, msg);
        return "同步发送消息成功：" + sendResult;
    }

    // 测试异步发送
    @PostMapping("/async/send")
    @Operation(summary = "异步发送消息", description = "异步发送消息到指定主题")
    public String sendAsyncMessage(@RequestParam String msg) {
        String topic = "demo-topic:demo-tag";
        rocketMQProducerService.sendAsyncMessage(topic, msg);
        return "异步发送消息请求已提交";
    }

    // 测试单向发送
    @PostMapping("/oneway/send")
    @Operation(summary = "单向发送消息", description = "单向发送消息到指定主题，不关心发送结果")
    public String sendOneWayMessage(@RequestParam String msg) {
        String topic = "demo-topic:demo-tag";
        rocketMQProducerService.sendOneWayMessage(topic, msg);
        return "单向发送消息完成";
    }

    @PostMapping("/send")
    @Operation(summary = "发送消息", description = "发送消息到指定主题，不关心发送结果")
    public String sendMessage(@RequestParam String topic, @RequestParam String message) {
        rocketMQProducerService.sendSyncMessage(topic, message);
        return "消息发送成功";
    }

    @PostMapping("/sendWithTag")
    @Operation(summary = "发送带标签消息", description = "发送带标签的消息到指定主题")
    public String sendMessageWithTag(@RequestParam String topic, @RequestParam String tag, @RequestParam String message) {
        rocketMQProducerService.sendMessageWithTag(topic, tag, message);
        return "带标签消息发送成功";
    }

    @PostMapping("/sendAsync")
    @Operation(summary = "异步发送消息", description = "异步发送消息到指定主题，不关心发送结果")
    public String sendAsyncMessage(@RequestParam String topic, @RequestParam String message) {
        rocketMQProducerService.sendAsyncMessage(topic, message);
        return "异步消息发送请求已提交";
    }
}