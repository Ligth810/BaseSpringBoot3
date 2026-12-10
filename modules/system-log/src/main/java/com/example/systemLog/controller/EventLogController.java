package com.example.systemLog.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.domain.R;
import com.example.common.excel.utils.ExcelUtil;
import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.log.enums.LogRateEnum;
import com.example.common.satoken.domain.LoginUserDO;
import com.example.common.satoken.utils.LoginHelper;
import com.example.systemLog.bo.eventLog.GetEventLogPageListBo;
import com.example.systemLog.mapper.EventLogMapper;
import com.example.systemLog.vo.eventLog.GetEventLogPageListVo;
import com.example.systemLog.service.EventLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Validated
@RestController
@RequestMapping("/eventLog")
@Tag(name = "操作日志管理")
public class EventLogController {

    @Autowired
    private EventLogService eventLogService;

    @Autowired
    private EventLogMapper eventLogMapper;

    @PostMapping("/getEventLogPageList")
    @Operation(summary = "获取操作日志列表")
    public R<Page<GetEventLogPageListVo>> getEventLogPageList(@Validated @RequestBody GetEventLogPageListBo bo) {
        Page<GetEventLogPageListVo> page = eventLogService.getEventLogPage(bo);
        return R.ok(page);
    }

    @PostMapping("/export")
    @Operation(summary = "导出操作日志记录")
    @Log(title = "操作日志", businessType= BusinessType.EXPORT,logRate= LogRateEnum.WARN)
    public void export(@RequestBody GetEventLogPageListBo operLog, HttpServletResponse response) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        String username = loginUser.getUsername();
        Long userTypeDm = loginUser.getUserTypeDm();
        List<GetEventLogPageListVo> data = eventLogMapper.getEventLogPage(operLog, username, userTypeDm);
        ExcelUtil.exportExcel(data, "事件日志", GetEventLogPageListVo.class, response);
    }

    @Operation(summary = "获取所有操作日志类型")
    @GetMapping("/getLogTypes")
    public R<List<String>> getLogTypes() {
        return R.ok(List.of("login", "system"));
    }
}
