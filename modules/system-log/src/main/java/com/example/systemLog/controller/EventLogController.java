package com.example.systemLog.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.common.core.domain.R;
import com.example.systemLog.bo.eventLog.GetEventLogPageListBo;
import com.example.systemLog.vo.eventLog.GetEventLogPageListVo;
import com.example.systemLog.service.EventLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/log")
@Tag(name = "日志管理")
public class EventLogController {

    @Autowired
    private EventLogService eventLogService;

    @PostMapping("/getLogPageList")
    @Operation(summary = "获取日志列表")
    public R<IPage<GetEventLogPageListVo>> getLogPageList(@Validated @RequestBody GetEventLogPageListBo bo) {
        IPage<GetEventLogPageListVo> page = eventLogService.getEventLogPageList(bo);
        return R.ok(page);
    }
}
