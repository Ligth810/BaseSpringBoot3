package com.example.systemLog.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.domain.R;
import com.example.common.excel.utils.ExcelUtil;
import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.log.enums.LogRateEnum;
import com.example.common.satoken.domain.LoginUserDO;
import com.example.common.satoken.utils.LoginHelper;
import com.example.systemLog.bo.systemLog.GetSystemLogPageBo;
import com.example.systemLog.vo.systemLog.BusinessTypeVO;
import com.example.systemLog.vo.systemLog.StatusVo;
import com.example.systemLog.vo.systemLog.SystemLogVo;
import com.example.systemLog.service.SystemLogService;
import com.example.systemLog.mapper.SystemLogMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@Validated
@RestController
@RequestMapping("/systemLog")
@Tag(name = "系统日志")
public class SystemLogController {

    @Autowired
    private SystemLogService systemLogService;

    @Autowired
    private SystemLogMapper systemLogMapper;

    @PostMapping("/getSystemLogPage")
    @Operation(summary = "获取系统日志记录列表")
    public R<Page<SystemLogVo>> getSystemLogPage(@RequestBody GetSystemLogPageBo bo) {
        return R.ok(systemLogService.getSystemLogPage(bo));
    }

    @PostMapping("/export")
    @Operation(summary = "导出系统日志记录")
    @Log(title = "系统日志", businessType= BusinessType.EXPORT,logRate= LogRateEnum.WARN)
    public void export(@RequestBody GetSystemLogPageBo operLog, HttpServletResponse response) {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        String username = loginUser.getUsername();
        Long userTypeDm = loginUser.getUserTypeDm();
        List<SystemLogVo> data = systemLogMapper.getSystemLogPage(operLog, username, userTypeDm);
        ExcelUtil.exportExcel(data, "操作日志", SystemLogVo.class, response);
    }

    @PostMapping("/removeSystemLog")
    @Operation(summary = "删除系统日志记录")
    @Log(title = "系统日志", businessType = BusinessType.DELETE,logRate= LogRateEnum.WARN)
    @Parameters({
            @Parameter(name = "operIds", description = "要删除的操作日志记录id列表", required = true)
    })
    public R<Void> remove(@Valid @NotNull(message = "请选择要删除的操作日志记录") List<Long> operIds) {
        return R.ok(systemLogMapper.deleteByIds(operIds));
    }

    @GetMapping("/getLogInfoById")
    @Operation(summary = "获取系统日志记录详情")
    @Log(title = "系统日志", businessType = BusinessType.OTHER,logRate= LogRateEnum.INFO)
    @Parameters({
            @Parameter(name = "id", description = "操作日志记录id", required = true)
    })
    public R<SystemLogVo> detail(Long id) {
        return systemLogService.selectLogById(id);
    }

    @PostMapping("/clean")
    @Operation(summary = "清空系统日志记录")
    @Log(title = "系统日志", businessType = BusinessType.DELETE,logRate= LogRateEnum.WARN)
    public R<Void> clean() {
        systemLogMapper.delete(new LambdaQueryWrapper<>());
        return R.ok();
    }

    @GetMapping("/getAllTitle")
    @Operation(summary = "获取所有模块名")
    public R<List<String>> getAllTitle() {
        return R.ok(systemLogMapper.getAllTitle());
    }

    @GetMapping("/getBusinessTypes")
    @Operation(summary = "获取所有业务类型")
    public R<List<BusinessTypeVO>> getBusinessTypes() {
        List<BusinessTypeVO> list = new ArrayList<>();
        list.add(new BusinessTypeVO("1",   "其它"));
        list.add(new BusinessTypeVO("2",   "登录"));
        list.add(new BusinessTypeVO("3",  "登出"));
        list.add(new BusinessTypeVO("4",  "查询"));
        list.add(new BusinessTypeVO("5",  "新增"));
        list.add(new BusinessTypeVO("6",  "修改"));
        list.add(new BusinessTypeVO("7",  "删除"));
        list.add(new BusinessTypeVO("8",   "授权"));
        list.add(new BusinessTypeVO("9",  "导出"));
        list.add(new BusinessTypeVO("10",  "导入"));
        list.add(new BusinessTypeVO("11",   "强退"));
        list.add(new BusinessTypeVO("12",  "上传"));
        list.add(new BusinessTypeVO("13", "验证码"));
        list.add(new BusinessTypeVO("14",    "邮件"));
        list.add(new BusinessTypeVO("15",     "短信"));
        return R.ok(list);
    }

    @GetMapping("/getAllRequestMethods")
    @Operation(summary = "获取所有请求方式")
    public R<List<String>> getAllRequestMethods() {
        return R.ok(systemLogMapper.getAllRequestMethods());
    }

    @Operation(summary = "获取操作状态列表")
    @GetMapping("/getStatusList")
    public R<List<StatusVo>> getStatusList() {
        List<StatusVo> list = new ArrayList<>();
        list.add(new StatusVo("0", "正常"));
        list.add(new StatusVo("1", "异常"));
        return R.ok(list);
    }

    @Operation(summary = "获取所有日志级别")
    @GetMapping("/getLogRates")
    public R<List<String>> getLogRates() {
        return R.ok(List.of("DEBUG", "INFO", "WARN", "ERROR"));
    }
}
