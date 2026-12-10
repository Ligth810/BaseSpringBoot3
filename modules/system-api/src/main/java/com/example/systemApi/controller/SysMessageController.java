package com.example.systemApi.controller;

import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.log.enums.LogRateEnum;
import com.example.systemApi.vo.message.SysMessageBoxVo;
import com.example.systemApi.service.ISysMessageService;
import com.example.common.core.domain.R;
import com.example.common.satoken.utils.LoginHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 消息记录控制器
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "消息记录")
@RequestMapping("/resource/message")
public class SysMessageController{

    private final ISysMessageService messageService;

    /**
     * 查询当前用户消息盒子数据
     *
     * @return 消息盒子数据
     */
    @GetMapping("/box")
    @Operation(summary = "查询当前用户消息盒子数据")
    @Log(title = "消息记录", businessType = BusinessType.SELECT,logRate= LogRateEnum.INFO)
    public R<SysMessageBoxVo> getBox() {
        return R.ok(messageService.queryMessageBox(LoginHelper.getUserId()));
    }
}
