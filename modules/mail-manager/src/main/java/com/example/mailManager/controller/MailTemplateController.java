package com.example.mailManager.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.domain.R;
import com.example.mailManager.bo.MailTemplateBo;
import com.example.mailManager.bo.MailTemplateQueryBo;
import com.example.mailManager.bo.MailTemplateRenderBo;
import com.example.mailManager.service.MailTemplateService;
import com.example.mailManager.vo.MailTemplateVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Validated
@RestController
@RequestMapping("/mail/template")
@Tag(name = "邮件模板管理", description = "邮件模板增删改查、占位符渲染预览")
public class MailTemplateController {

    @Autowired
    private MailTemplateService mailTemplateService;

    @PostMapping("/page")
    @Operation(summary = "分页查询邮件模板")
    public R<Page<MailTemplateVo>> page(@Valid @RequestBody MailTemplateQueryBo bo) {
        return R.ok(mailTemplateService.pageList(bo));
    }

    @PostMapping("/get")
    @Operation(summary = "根据ID查询邮件模板")
    @Parameters({
        @Parameter(name = "id", description = "邮件模板ID", required = true)
    })
    public R<MailTemplateVo> getById(Long id) {
        return R.ok(mailTemplateService.getById(id));
    }

    @PostMapping("/add")
    @Operation(summary = "新增邮件模板", description = "模板编码唯一，正文支持 ${key} 占位符")
    public R<Boolean> add(@Valid @RequestBody MailTemplateBo bo) {
        return R.ok(mailTemplateService.add(bo));
    }

    @PostMapping("/update")
    @Operation(summary = "修改邮件模板")
    public R<Boolean> update(@Valid @RequestBody MailTemplateBo bo) {
        return R.ok(mailTemplateService.update(bo));
    }

    @PostMapping("/delete")
    @Operation(summary = "批量删除邮件模板")
    @Parameters({
        @Parameter(name = "ids", description = "邮件模板ID列表", required = true, example = "1,2,3")
    })
    public R<Boolean> delete(List<Long> ids) {
        return R.ok(mailTemplateService.deleteByIds(ids));
    }

    @PostMapping("/render")
    @Operation(summary = "模板渲染预览", description = "按占位符参数渲染主题和正文，不发送邮件")
    public R<String[]> render(@Valid @RequestBody MailTemplateRenderBo bo) {
        return R.ok(mailTemplateService.renderByCode(bo.getTemplateCode(), bo.getParams()));
    }
}
