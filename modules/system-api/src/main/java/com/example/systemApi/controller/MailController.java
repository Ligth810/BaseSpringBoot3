package com.example.systemApi.controller;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.extra.mail.MailException;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.utils.BeanCopyUtils;
import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.log.enums.LogRateEnum;
import com.example.common.mail.constant.EmailBusinessType;
import com.example.common.mail.utils.EmailTemplateUtil;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.systemApi.bo.mail.*;
import com.example.systemApi.mapper.SysMailTemplateMapper;
import com.example.systemApi.service.MailService;
import com.example.common.mail.utils.MailUtils;
import com.example.common.core.domain.R;
import com.example.systemApi.vo.mail.MailTemplateVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Validated
@RestController
@RequestMapping("/mail")
@Tag(name = "邮件服务")
public class MailController {

    @Autowired
    private MailService mailService;

    @Autowired
    private SysMailTemplateMapper sysMailTemplateMapper;

    @PostMapping("/sendCode")
    @Operation(summary = "发送邮箱验证码", description = "发送邮箱验证码到指定邮箱")
    @Log(title = "邮件服务", businessType = BusinessType.CAPTCHA,logRate= LogRateEnum.INFO)
    public R<String> sendVerificationCode(@Valid @RequestBody SendEmailCodeBo bo) {
        return mailService.sendVerificationCode(bo);
    }

    @PostMapping("/verifyCode")
    @Operation(summary = "验证邮箱验证码", description = "验证邮箱验证码是否正确")
    @Parameters({
            @Parameter(description = "邮箱地址", required = true),
            @Parameter(description = "验证码", required = false),
            @Parameter(description = "业务类型", required = false)
    })
    @Log(title = "邮件服务", businessType = BusinessType.MAIL,logRate= LogRateEnum.INFO)
    public R<String> verifyCode(String email, String code, String businessType) {
        return mailService.verifyCode(email, code, businessType);
    }

    @GetMapping("/checkCode")
    @Operation(summary = "检查验证码是否存在", description = "检查验证码是否已发送且未过期")
    @Parameters({
            @Parameter(description = "邮箱地址", required = true),
            @Parameter(description = "业务类型", required = false)
    })
    @Log(title = "邮件服务", businessType = BusinessType.MAIL,logRate= LogRateEnum.INFO)
    public Boolean checkCodeExists(String email, String businessType) {
        return mailService.checkCodeExists(email, businessType);
    }

    @Operation(summary = "发送邮件")
    @Parameters({
            @Parameter(name = "to", description = "接收人邮箱地址（多个收件人用,或;分隔）", in = ParameterIn.QUERY, required = false),
            @Parameter(name = "subject", description = "标题", in = ParameterIn.QUERY, required = true),
            @Parameter(name = "text", description = "内容", in = ParameterIn.QUERY, required = true)
    })
    @PostMapping(value = "/sendEmail")
    @Log(title = "邮件服务", businessType = BusinessType.MAIL,logRate= LogRateEnum.INFO)
    public R<String> sendEmail(String to, String subject, String text) {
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
    @Log(title = "邮件服务", businessType = BusinessType.MAIL,logRate= LogRateEnum.INFO)
    public R<String> sendEmailWithAttachment(String to, String subject, String text, @RequestPart @RequestParam(name = "files",required = false) MultipartFile[] files) throws Exception{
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

    @PostMapping(value = "/sendMultipart", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "发送邮件（multipart）", description = "bo 为 JSON part；templateCode 不传使用主题/正文直发；支持多附件")
    @Log(title = "邮件服务", businessType = BusinessType.MAIL,logRate= LogRateEnum.INFO)
    public R<String> sendMultipart(@RequestPart("bo") MailSendBo bo,
                                   @RequestPart(value = "files", required = false) MultipartFile[] files) {
        return mailService.send(bo, files);
    }

    @PostMapping(value = "/sendJSON", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "发送邮件（JSON）", description = "templateCode 不传使用主题/正文直发，无附件场景")
    @Log(title = "邮件服务", businessType = BusinessType.MAIL,logRate= LogRateEnum.INFO)
    public R<String> sendJson(@Valid @RequestBody MailSendBo bo) {
        return mailService.send(bo, null);
    }

    @PostMapping("/getTemplatePage")
    @Operation(summary = "分页查询邮件模板")
    @Log(title = "邮件服务", businessType = BusinessType.SELECT,logRate= LogRateEnum.INFO)
    public R<Page<MailTemplateVo>> getTemplatePage(@Valid @RequestBody MailTemplateQueryBo bo) {
        PageParam pageParam= BeanCopyUtils.copy(bo, new PageParam());
        return R.ok(sysMailTemplateMapper.selectTemplatePage(pageParam.build(), bo));
    }

    @PostMapping("/getTemplateById")
    @Operation(summary = "根据ID查询邮件模板")
    @Parameters({
            @Parameter(name = "id", description = "邮件模板ID", required = true)
    })
    @Log(title = "邮件服务", businessType = BusinessType.SELECT,logRate= LogRateEnum.INFO)
    public R<MailTemplateVo> getTemplateById(@Valid @NotNull Long id) {
        return R.ok(sysMailTemplateMapper.selectVoById(id, MailTemplateVo.class));
    }

    @PostMapping("/addTemplate")
    @Operation(summary = "新增邮件模板", description = "模板编码唯一，正文支持 ${key} 占位符")
    @Log(title = "邮件服务", businessType = BusinessType.INSERT,logRate= LogRateEnum.WARN)
    public R<String> addTemplate(@Valid @RequestBody MailTemplateBo bo) {
        return R.ok(mailService.add(bo));
    }

    @PostMapping("/updateTemplate")
    @Operation(summary = "修改邮件模板")
    @Log(title = "邮件服务", businessType = BusinessType.UPDATE,logRate= LogRateEnum.WARN)
    public R<String> updateTemplate(@Valid @RequestBody MailTemplateBo bo) {
        return R.ok(mailService.update(bo));
    }

    @PostMapping("/deleteTemplate")
    @Operation(summary = "批量删除邮件模板")
    @Parameters({
            @Parameter(name = "ids", description = "邮件模板ID列表", required = true, example = "1,2,3")
    })
    @Log(title = "邮件服务", businessType = BusinessType.DELETE,logRate= LogRateEnum.WARN)
    public R<String> deleteTemplate(@RequestBody List<Long> ids) {
        sysMailTemplateMapper.deleteByIds(ids);
        return R.ok("删除成功");
    }

    @PostMapping("/renderTemplate")
    @Operation(summary = "模板渲染预览", description = "按占位符参数渲染主题和正文，不发送邮件")
    @Log(title = "邮件服务", businessType = BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<String[]> renderTemplate(@Valid @RequestBody MailTemplateRenderBo bo) {
        return R.ok(mailService.renderByCode(bo.getTemplateCode(), bo.getParams()));
    }

    @GetMapping("/operations")
    @Operation(summary = "获取邮件操作列表", description = "读取 EmailTemplateUtil 支持的操作名称，直接从常量构建，不落数据库")
    @Log(title = "邮件服务", businessType = BusinessType.SELECT,logRate= LogRateEnum.INFO)
    public R<List<String>> getOperations() {
        List<String> operations = Stream.of(
                EmailBusinessType.USER_REGISTER,
                EmailBusinessType.USER_LOGIN,
                EmailBusinessType.RESET_PASSWORD,
                EmailBusinessType.CHANGE_EMAIL,
                EmailBusinessType.BIND_EMAIL,
                EmailBusinessType.UNBIND_EMAIL,
                EmailBusinessType.PAYMENT_VERIFY,
                EmailBusinessType.IDENTITY_VERIFY,
                EmailBusinessType.SECURITY_OPERATION,
                EmailBusinessType.TEST,
                EmailBusinessType.DEFAULT
        ).map(EmailTemplateUtil::getOperationDescription).toList();
        return R.ok(operations);
    }
}