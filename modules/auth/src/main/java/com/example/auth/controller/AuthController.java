package com.example.auth.controller;

import com.example.api.captcha.service.LineCaptchaService;
import com.example.auth.service.AuthService;
import com.example.common.domain.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/auth")
@Tag(name = "登录接口")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private LineCaptchaService lineCaptchaService;

    // 原登录接口（带验证码）已注释
    // @PostMapping("/login")
    // @Operation(summary = "用户登录")
    // public R<String> login(@Valid @RequestBody PasswordLoginDto dto) {
    //     return userService.login(dto);
    // }

    @PostMapping("/login")
    @Operation(summary = "用户登录（简单模式）")
    public R<String> login(
            @RequestParam String username,
            @RequestParam String password) {
        return authService.simpleLogin(username, password);
    }

    @PostMapping("/getLineCaptcha")
    @Operation(summary = "获取线段干扰验证码（图片流方式）")
    public void getLineCaptchaStream(HttpServletResponse response) {
        lineCaptchaService.getLineCaptchaStream(response);
    }
}
//public R<List<GcmcwcVo>> getAllGcmcwcList(@Valid @RequestBody SlgcwcymaztzqkhzPageListBo bo) {
//    PageParam pageParam = BeanCopyUtils.copy(bo,new PageParam());
//    Page<GcmcwcVo> page = ymazwctzService.getAllGcmcwcList(pageParam,bo);
//    return R.ok(page);
//}

//public void exportAllGcmcwcData(@Valid @RequestBody SlgcwcymaztzqkhzPageListBo bo) {
//    Page<GcmcwcVo> page = ymazwctzService.getAllGcmcwcList(null,bo);
//    List<GcmcwcVo> data = page.getRecords();
//    try {
//        final javax.servlet.http.HttpServletResponse response = ServletUtils.getResponse();
//        FileUtils.setAttachmentResponseHeader(response, "水利工程完成移民安置投资情况汇总台账"+ DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)+".xls");
//        EasyExcel.write(response.getOutputStream(),GcmcwcVo.class)
//                .excelType(ExcelTypeEnum.XLS)
//                //一定要设置true，否则写入结束时不会自动关闭文件流
//                .autoCloseStream(true)
//                .sheet("Sheet1")
//                .doWrite(data);
//    }catch (Exception e){
//        e.printStackTrace();
//        R.serviceException("导出移民安置完成投资情况汇总失败",e.getMessage());
//    }
//}