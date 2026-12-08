package com.example.mailManager.controller;

import com.example.common.core.domain.R;
import com.example.mailManager.bo.MailSendBo;
import com.example.mailManager.service.MailSendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Validated
@RestController
@RequestMapping("/mail/send")
@Tag(name = "邮件发送", description = "通用邮件发送（可选发件账号、场景、模板、附件），发送记录自动落库")
public class MailSendController {

    @Autowired
    private MailSendService mailSendService;

    @PostMapping(value = "/send", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "发送邮件", description = "accountId 不传使用默认账号；templateCode 不传使用主题/正文直发；支持多附件")
    public R<String> send(@RequestPart("bo") @Valid MailSendBo bo,
                          @RequestPart(value = "files", required = false) MultipartFile[] files) {
        return R.ok("邮件发送成功", mailSendService.send(bo, files));
    }
}
