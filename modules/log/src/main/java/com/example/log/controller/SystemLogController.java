package com.example.log.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.domain.R;
import com.example.common.core.utils.BeanCopyUtils;
import com.example.common.excel.utils.ExcelUtil;
import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.log.pojo.dto.systemLog.GetSystemLogPageDto;
import com.example.log.pojo.dto.systemLog.SystemLogDto;
import com.example.log.pojo.vo.systemLog.SystemLogVo;
import com.example.log.service.SystemLogService;
import com.example.log.mapper.SystemLogMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("log")
@Tag(name = "操作日志")
public class SystemLogController {

    @Autowired
    private SystemLogService systemLogService;

    @Autowired
    private SystemLogMapper systemLogMapper;

    @PostMapping("/list")
    @Operation(summary = "获取操作日志记录列表")
    public Page<SystemLogVo> list(@RequestBody GetSystemLogPageDto dto) {
        PageParam pageParam = BeanCopyUtils.copy(dto,new PageParam());
        return systemLogService.selectPageLogList(dto, pageParam);
    }

    @Log(title = "操作日志", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @Operation(summary = "导出操作日志记录")
    public void export(@RequestBody GetSystemLogPageDto operLog, HttpServletResponse response) {
        List<SystemLogVo> list = systemLogMapper.selectLogList(operLog);
        ExcelUtil.exportExcel(list, "操作日志", SystemLogVo.class, response);
    }

    @Log(title = "操作日志", businessType = BusinessType.DELETE)
    @PostMapping("/{operIds}")
    @Operation(summary = "删除操作日志记录")
    public R<Void> remove(@PathVariable @RequestBody Long[] operIds) {
        return R.ok(systemLogService.deleteLogByIds(operIds));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取操作日志记录详情")
    @Log(title = "操作日志", businessType = BusinessType.OTHER)
    public R<SystemLogVo> detail(@PathVariable Long id) {
        return systemLogService.selectLogById(id);
    }

    @Log(title = "操作日志", businessType = BusinessType.CLEAN)
    @PostMapping("/clean")
    @Operation(summary = "清空操作日志记录")
    public R<Void> clean() {
        systemLogService.cleanLog();
        return R.ok();
    }
}
