package com.example.systemApi.controller;

import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.log.enums.LogRateEnum;
import com.example.systemApi.rocketmq.producer.ProducerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.apache.rocketmq.client.producer.SendResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/message")
@Tag(name = "RocketMQ消息发送测试接口")
public class MessageSendController {

    @Resource
    private ProducerService producerService;

    // 测试同步发送
    @PostMapping("/sync/send")
    @Operation(summary = "同步发送消息", description = "同步发送消息到指定主题")
    @Log(title = "RocketMQ消息发送测试接口", businessType = BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public String sendSyncMessage(@RequestParam String msg) {
        // 主题名：demo-topic，标签：demo-tag（标签用于消息过滤）
        String topic = "demo-topic:demo-tag";
        SendResult sendResult = producerService.sendSyncMessage(topic, msg);
        return "同步发送消息成功：" + sendResult;
    }

    // 测试单向发送
    @PostMapping("/oneway/send")
    @Operation(summary = "单向发送消息", description = "单向发送消息到指定主题，不关心发送结果")
    @Log(title = "RocketMQ消息发送测试接口", businessType = BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public String sendOneWayMessage(@RequestParam String msg) {
        String topic = "demo-topic:demo-tag";
        producerService.sendOneWayMessage(topic, msg);
        return "单向发送消息完成";
    }

    // 测试异步发送
    @PostMapping("/async/send")
    @Operation(summary = "异步发送消息", description = "异步发送消息到指定主题")
    @Log(title = "RocketMQ消息发送测试接口", businessType = BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public String sendAsyncMessage(@RequestParam String msg) {
        String topic = "demo-topic:demo-tag";
        producerService.sendAsyncMessage(topic, msg);
        return "异步发送消息请求已提交";
    }

    @PostMapping("/sendWithTag")
    @Operation(summary = "发送带标签消息", description = "发送带标签的消息到指定主题")
    @Log(title = "RocketMQ消息发送测试接口", businessType = BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public String sendMessageWithTag(@RequestParam String topic, @RequestParam String tag, @RequestParam String message) {
        producerService.sendMessageWithTag(topic, tag, message);
        return "带标签消息发送成功";
    }
}