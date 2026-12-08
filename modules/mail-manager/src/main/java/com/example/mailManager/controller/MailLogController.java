package com.example.mailManager.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.domain.R;
import com.example.mailManager.bo.MailLogQueryBo;
import com.example.mailManager.service.MailLogService;
import com.example.mailManager.vo.MailLogVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/mail/log")
@Tag(name = "邮件发送记录", description = "邮件发送记录分页查询")
public class MailLogController {

    @Autowired
    private MailLogService mailLogService;

    @PostMapping("/page")
    @Operation(summary = "分页查询发送记录")
    public R<Page<MailLogVo>> page(@Valid @RequestBody MailLogQueryBo bo) {
        return R.ok(mailLogService.pageList(bo));
    }
}
