package com.example.systemApi.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.domain.R;
import com.example.common.mail.constant.EmailBusinessType;
import com.example.common.mail.utils.EmailTemplateUtil;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.systemApi.bo.mail.*;
import com.example.systemApi.mapper.MailLogMapper;
import com.example.systemApi.mapper.MailTemplateMapper;
import com.example.systemApi.service.MailSendService;
import com.example.systemApi.vo.mail.MailLogVo;
import com.example.systemApi.vo.mail.MailTemplateVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 邮件发送接口（新增接口：支持自定义模板选择，使用配置文件默认邮箱，不影响原有 /email/** 功能）
 */
@Validated
@RestController
@RequestMapping("/mailplus")
@Tag(name = "邮件发送", description = "通用邮件发送（可选模板、占位符参数、附件），发送记录自动落库")
public class MailSendController {

    @Autowired
    private MailLogMapper mailLogMapper;

    @Autowired
    private MailSendService mailSendService;

    @Autowired
    private MailTemplateMapper mailTemplateMapper;

    @PostMapping(value = "/sendMultipart", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "发送邮件（multipart）", description = "bo 为 JSON part；templateCode 不传使用主题/正文直发；支持多附件")
    public R<String> sendMultipart(@RequestPart("bo") MailSendBo bo,
                                   @RequestPart(value = "files", required = false) MultipartFile[] files) {
        return mailSendService.send(bo, files);
    }

    @PostMapping(value = "/sendJSON", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "发送邮件（JSON）", description = "templateCode 不传使用主题/正文直发，无附件场景")
    public R<String> sendJson(@RequestBody MailSendBo bo) {
        return mailSendService.send(bo, null);
    }

    @PostMapping("/getLogPage")
    @Operation(summary = "分页查询发送记录")
    public R<Page<MailLogVo>> getLogPage(@Valid @RequestBody MailLogQueryBo bo) {
        // QueryBo 分页字段为 Integer，PageParam 为 int，new PageParam() 默认值为 0，需手动设置，否则 LIMIT 0 查不到数据
        PageParam pageParam = new PageParam();
        pageParam.setPageNum(bo.getPageNum() == null ? PageParam.DEFAULT_PAGE_NUM : bo.getPageNum());
        pageParam.setPageSize(bo.getPageSize() == null ? 10 : bo.getPageSize());
        Page<MailLogVo> page = mailLogMapper.selectLogPage(pageParam.build(), bo);
        return R.ok(page);
    }

    @PostMapping("/getTemplatePage")
    @Operation(summary = "分页查询邮件模板")
    public R<Page<MailTemplateVo>> getTemplatePage(@Valid @RequestBody MailTemplateQueryBo bo) {
        // QueryBo 分页字段为 Integer，PageParam 为 int，new PageParam() 默认值为 0，需手动设置，否则 LIMIT 0 查不到数据
        PageParam pageParam = new PageParam();
        pageParam.setPageNum(bo.getPageNum() == null ? PageParam.DEFAULT_PAGE_NUM : bo.getPageNum());
        pageParam.setPageSize(bo.getPageSize() == null ? 10 : bo.getPageSize());
        return R.ok(mailTemplateMapper.selectTemplatePage(pageParam.build(), bo));
    }

    @PostMapping("/getTemplateById")
    @Operation(summary = "根据ID查询邮件模板")
    @Parameters({
            @Parameter(name = "id", description = "邮件模板ID", required = true)
    })
    public R<MailTemplateVo> getTemplateById(Long id) {
        return R.ok(mailTemplateMapper.selectVoById(id, MailTemplateVo.class));
    }

    @PostMapping("/addTemplate")
    @Operation(summary = "新增邮件模板", description = "模板编码唯一，正文支持 ${key} 占位符")
    public R<String> addTemplate(@Valid @RequestBody MailTemplateBo bo) {
        return R.ok(mailSendService.add(bo));
    }

    @PostMapping("/updateTemplate")
    @Operation(summary = "修改邮件模板")
    public R<String> updateTemplate(@Valid @RequestBody MailTemplateBo bo) {
        return R.ok(mailSendService.update(bo));
    }

    @PostMapping("/deleteTemplate")
    @Operation(summary = "批量删除邮件模板")
    @Parameters({
            @Parameter(name = "ids", description = "邮件模板ID列表", required = true, example = "1,2,3")
    })
    public R<String> deleteTemplate(@RequestBody List<Long> ids) {
        mailTemplateMapper.deleteByIds(ids);
        return R.ok("删除成功");
    }

    @PostMapping("/renderTemplate")
    @Operation(summary = "模板渲染预览", description = "按占位符参数渲染主题和正文，不发送邮件")
    public R<String[]> renderTemplate(@Valid @RequestBody MailTemplateRenderBo bo) {
        return R.ok(mailSendService.renderByCode(bo.getTemplateCode(), bo.getParams()));
    }

    @GetMapping("/operations")
    @Operation(summary = "获取邮件操作列表", description = "读取 EmailTemplateUtil 支持的操作名称，直接从常量构建，不落数据库")
    public R<List<String>> getOperations() {
        List<String> operations = List.of(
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
        ).stream().map(EmailTemplateUtil::getOperationDescription).toList();
        return R.ok(operations);
    }
}
