package com.example.systemLog.controller;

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
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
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

    @PostMapping("/{operIds}")
    @Operation(summary = "删除系统日志记录")
    @Log(title = "系统日志", businessType = BusinessType.DELETE,logRate= LogRateEnum.WARN)
    public R<Void> remove(@PathVariable @RequestBody Long[] operIds) {
        return R.ok(systemLogService.deleteLogByIds(operIds));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取系统日志记录详情")
    @Log(title = "系统日志", businessType = BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<SystemLogVo> detail(@PathVariable Long id) {
        return systemLogService.selectLogById(id);
    }

    @PostMapping("/clean")
    @Operation(summary = "清空系统日志记录")
    @Log(title = "系统日志", businessType = BusinessType.DELETE,logRate= LogRateEnum.WARN)
    public R<Void> clean() {
        systemLogService.cleanLog();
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
        list.add(new BusinessTypeVO("OTHER",   "其它"));
        list.add(new BusinessTypeVO("LOGIN",   "登录"));
        list.add(new BusinessTypeVO("LOGOUT",  "登出"));
        list.add(new BusinessTypeVO("SELECT",  "查询"));
        list.add(new BusinessTypeVO("INSERT",  "新增"));
        list.add(new BusinessTypeVO("UPDATE",  "修改"));
        list.add(new BusinessTypeVO("DELETE",  "删除"));
        list.add(new BusinessTypeVO("GRANT",   "授权"));
        list.add(new BusinessTypeVO("EXPORT",  "导出"));
        list.add(new BusinessTypeVO("IMPORT",  "导入"));
        list.add(new BusinessTypeVO("FORCE",   "强退"));
        list.add(new BusinessTypeVO("UPLOAD",  "上传"));
        list.add(new BusinessTypeVO("CAPTCHA", "验证码"));
        list.add(new BusinessTypeVO("MAIL",    "邮件"));
        list.add(new BusinessTypeVO("SMS",     "短信"));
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
