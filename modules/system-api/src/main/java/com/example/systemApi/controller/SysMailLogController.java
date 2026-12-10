package com.example.systemApi.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.domain.R;
import com.example.common.core.utils.BeanCopyUtils;
import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.log.enums.LogRateEnum;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.systemApi.bo.mail.MailLogQueryBo;
import com.example.systemApi.mapper.SysMailLogMapper;
import com.example.systemApi.vo.mail.MailLogVo;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 邮件发送记录表(SysMailLog)表控制层
 *
 * @author 黄家力
 * @since 2026-12-09 23:11:47
 */
@RestController
@RequestMapping("sysMailLog")
@Tag(name = "邮件发送记录")
public class SysMailLogController {

    @Autowired
    private SysMailLogMapper sysMailLogMapper;

    @PostMapping("/getLogPage")
    @Operation(summary = "分页查询发送记录")
    @Log(title = "邮件发送记录", businessType = BusinessType.SELECT,logRate= LogRateEnum.INFO)
    public R<Page<MailLogVo>> getLogPage(@Valid @RequestBody MailLogQueryBo bo) {
        PageParam pageParam= BeanCopyUtils.copy(bo, new PageParam());
        return R.ok(sysMailLogMapper.selectLogPage(pageParam.build(), bo));
    }
}
