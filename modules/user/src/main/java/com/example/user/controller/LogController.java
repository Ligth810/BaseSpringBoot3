package com.example.user.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.domain.R;
import com.example.common.core.utils.BeanCopyUtils;
import com.example.common.excel.utils.ExcelUtil;
import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.user.mapper.LogMapper;
import com.example.user.pojo.dto.log.LogDto;
import com.example.user.pojo.vo.log.LogVo;
import com.example.user.service.LogService;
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
public class LogController {

    @Autowired
    private LogService logService;

    @Autowired
    private LogMapper logMapper;

    @PostMapping("/list")
    @Operation(summary = "获取操作日志记录列表")
    public Page<LogVo> list(@RequestBody LogDto dto) {
        PageParam pageParam = BeanCopyUtils.copy(dto,new PageParam());
        return logService.selectPageLogList(dto, pageParam);
    }

    @Log(title = "操作日志", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @Operation(summary = "导出操作日志记录")
    public void export(@RequestBody LogDto operLog, HttpServletResponse response) {
        List<LogVo> list = logMapper.selectLogList(operLog);
        ExcelUtil.exportExcel(list, "操作日志", LogVo.class, response);
    }

    @Log(title = "操作日志", businessType = BusinessType.DELETE)
    @PostMapping("/{operIds}")
    @Operation(summary = "删除操作日志记录")
    public R<Void> remove(@PathVariable @RequestBody Long[] operIds) {
        return R.ok(logService.deleteLogByIds(operIds));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取操作日志记录详情")
    public R<LogVo> detail(@PathVariable Long id) {
        return R.ok(logService.selectLogById(id));
    }

    @Log(title = "操作日志", businessType = BusinessType.CLEAN)
    @PostMapping("/clean")
    @Operation(summary = "清空操作日志记录")
    public R<Void> clean() {
        logService.cleanLog();
        return R.ok();
    }
}
