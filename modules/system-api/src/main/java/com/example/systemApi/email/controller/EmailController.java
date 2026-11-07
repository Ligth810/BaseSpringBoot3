package com.example.systemApi.email.controller;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.extra.mail.MailException;
import com.example.systemApi.email.EmailDto.SendEmailCodeDto;
import com.example.systemApi.email.service.EmailService;
import com.example.common.mail.utils.MailUtils;
import com.example.common.core.domain.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Validated
@RestController
@RequestMapping("/email")
@Tag(name = "邮件服务", description = "邮件验证码发送与验证接口")
public class EmailController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/sendCode")
    @Operation(summary = "发送邮箱验证码", description = "发送邮箱验证码到指定邮箱")
    public R<String> sendVerificationCode(@Valid @RequestBody SendEmailCodeDto dto) {
        return emailService.sendVerificationCode(dto);
    }

    @PostMapping("/verifyCode")
    @Operation(summary = "验证邮箱验证码", description = "验证邮箱验证码是否正确")
    @Parameters({
            @Parameter(description = "邮箱地址", required = true),
            @Parameter(description = "验证码", required = false),
            @Parameter(description = "业务类型", required = false)
    })
    public R<String> verifyCode(String email, String code, String businessType) {
        return emailService.verifyCode(email, code, businessType);
    }

    @GetMapping("/checkCode")
    @Operation(summary = "检查验证码是否存在", description = "检查验证码是否已发送且未过期")
    @Parameters({
            @Parameter(description = "邮箱地址", required = true),
            @Parameter(description = "业务类型", required = false)
    })
    public Boolean checkCodeExists(String email, String businessType) {
        return emailService.checkCodeExists(email, businessType);
    }

    @Operation(summary = "发送邮件")
    @Parameters({
            @Parameter(name = "to", description = "接收人邮箱地址（多个收件人用,或;分隔）", in = ParameterIn.QUERY, required = false),
            @Parameter(name = "subject", description = "标题", in = ParameterIn.QUERY, required = true),
            @Parameter(name = "text", description = "内容", in = ParameterIn.QUERY, required = true)
    })
    @PostMapping(value = "/sendEmail")
    public R sendEmail(String to, String subject, String text) {
        try {
            MailUtils.sendText(to, subject, text);
        }catch (MailException me) {
            return R.fail(me.getMessage());
        }
        return R.ok("邮件发送成功");
    }

    @Operation(summary = "发送邮件（可带附件）")
    @Parameters({
            @Parameter(name = "to", description = "接收人邮箱地址（多个收件人用,或;分隔）", in = ParameterIn.QUERY, required = true),
            @Parameter(name = "subject", description = "标题", in = ParameterIn.QUERY, required = true),
            @Parameter(name = "text", description = "内容", in = ParameterIn.QUERY, required = true)
    })
    @PostMapping(value = "/sendEmailWithAttachment")
    public R sendEmailWithAttachment(String to, String subject, String text, @RequestPart @RequestParam(name = "files",required = false) MultipartFile[] files) throws Exception{
        List<File> fileList = new ArrayList<>();
        try {
            if(files!=null && files.length > 0){
                for (MultipartFile file : files) {
                    String fileName = file.getOriginalFilename();
                    File newfile = new File(fileName);
                    FileUtils.copyInputStreamToFile(file.getInputStream(), newfile);
                    fileList.add(newfile);
                }
                MailUtils.sendText(to, subject, text, ArrayUtil.toArray(fileList, File.class));
            }else {
                MailUtils.sendText(to, subject, text);
            }
        }catch (MailException me) {
            return R.fail(me.getMessage());
        }catch (Exception e){
            throw e;
        }finally {
            if(fileList.size()>0){
                for(File file:fileList){
                    if(file.exists()){
                        file.delete();
                    }
                }
            }
        }
        return R.ok("邮件发送成功");
    }

}