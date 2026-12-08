package com.example.mailManager.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.domain.R;
import com.example.mailManager.bo.MailAccountBo;
import com.example.mailManager.bo.MailAccountQueryBo;
import com.example.mailManager.service.MailAccountService;
import com.example.mailManager.vo.MailAccountVo;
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
@RequestMapping("/mail/account")
@Tag(name = "邮箱账号管理", description = "邮箱账号增删改查、切换默认、连通性测试")
public class MailAccountController {

    @Autowired
    private MailAccountService mailAccountService;

    @PostMapping("/page")
    @Operation(summary = "分页查询邮箱账号")
    public R<Page<MailAccountVo>> page(@Valid @RequestBody MailAccountQueryBo bo) {
        return R.ok(mailAccountService.pageList(bo));
    }

    @PostMapping("/get")
    @Operation(summary = "根据ID查询邮箱账号")
    @Parameters({
        @Parameter(name = "id", description = "邮箱账号ID", required = true)
    })
    public R<MailAccountVo> getById(Long id) {
        return R.ok(mailAccountService.getById(id));
    }

    @PostMapping("/add")
    @Operation(summary = "新增邮箱账号", description = "授权码 SM4 加密存储，首个账号自动设为默认")
    public R<Boolean> add(@Valid @RequestBody MailAccountBo bo) {
        return R.ok(mailAccountService.add(bo));
    }

    @PostMapping("/update")
    @Operation(summary = "修改邮箱账号", description = "授权码留空表示不修改")
    public R<Boolean> update(@Valid @RequestBody MailAccountBo bo) {
        return R.ok(mailAccountService.update(bo));
    }

    @PostMapping("/delete")
    @Operation(summary = "批量删除邮箱账号", description = "默认账号被删后自动指定第一个启用账号为默认")
    @Parameters({
        @Parameter(name = "ids", description = "邮箱账号ID列表", required = true, example = "1,2,3")
    })
    public R<Boolean> delete(@Valid @RequestBody List<Long> ids) {
        return R.ok(mailAccountService.deleteByIds(ids));
    }

    @PostMapping("/setDefault")
    @Operation(summary = "切换默认邮箱账号")
    @Parameters({
        @Parameter(name = "id", description = "邮箱账号ID", required = true)
    })
    public R<Boolean> setDefault(Long id) {
        return R.ok(mailAccountService.setDefault(id));
    }

    @PostMapping("/testSend")
    @Operation(summary = "账号连通性测试", description = "向指定邮箱发送测试邮件验证账号配置")
    @Parameters({
        @Parameter(name = "id", description = "邮箱账号ID", required = true),
        @Parameter(name = "to", description = "测试收件邮箱", required = true)
    })
    public R<String> testSend(Long id, String to) {
        return R.ok("测试邮件发送成功", mailAccountService.testSend(id, to));
    }
}
