package com.example.systemApi.controller.message;

import com.example.api.log.domain.dto.PushPayloadDTO;
import com.example.api.message.service.MessageService;
import com.example.common.core.domain.R;
import com.example.common.core.enums.PushSourceEnum;
import com.example.common.core.enums.PushTypeEnum;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/websocket")
@Tag(name = "websocket发送消息接口")
public class WebSocketController {

    private final MessageService messageService;

    /**
     * 发布消息
     *
     * @param userId  目标用户
     * @param message 发送内容
     */
    @GetMapping("/send")
    @Operation(summary = "发送消息")
    public R<Void> send(String userId, String message) {
        PushPayloadDTO payload = PushPayloadDTO.of(
            PushTypeEnum.MESSAGE,
            PushSourceEnum.BACKEND,
            message,
            null
        );
        if (userId == null) {
            messageService.publishAll(payload);
        } else {
            messageService.publishMessage(List.of(userId), payload);
        }
        return R.ok("操作成功");
    }
}
