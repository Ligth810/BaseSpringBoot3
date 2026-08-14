package com.example.user.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.domain.R;
import com.example.common.enums.MsgEnum;
import com.example.common.file.FileUtils;
import com.example.common.file.ServletUtils;
import com.example.common.idempotent.annotation.RepeatSubmit;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.common.saToken.domain.LoginUserDO;
import com.example.common.utils.BeanCopyUtils;
import com.example.common.utils.ip.AddressUtils;
import com.example.user.pojo.Do.UserDo;
import com.example.user.pojo.dto.user.SelectUserListDto;
import com.example.user.pojo.dto.user.UserRegisterDto;
import com.example.user.pojo.vo.user.GetUserByIdVo;
import com.example.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.List;

@Validated
@RestController
@RequestMapping("/user")
@Tag(name = "用户管理")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public R<String> register(@Valid @RequestBody UserRegisterDto dto) {
        return userService.register(dto);
    }

    @GetMapping("/test")
    @Operation(summary = "测试")
    public String test() {
        String ip = com.example.common.utils.ServletUtils.getClientIP();
        String address = AddressUtils.getRealAddressByIP(ip);
        return "当前IP：" + ip + "，当前地址：" + address;
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出")
    public R<String> logout() {
        StpUtil.logout();
        return R.ok(MsgEnum.LOGOUT_SUCCESS.getMsg());
    }

    @PostMapping("/info")
    @Operation(summary = "获取用户信息")
    @RepeatSubmit
    public R<LoginUserDO> getUserInfo() {
        return userService.getUserInfo();
    }

    @PostMapping("/disableUser")
    @Operation(summary = "禁用用户")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    public R<String> disableUser(@RequestParam @NotBlank(message = "用户id不能为空") String id) {
        return userService.disableUser(id);
    }

    @PostMapping("/cancelDisableUser")
    @Operation(summary = "取消禁用用户")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    public R<String> cancelDisableUser(@RequestParam @NotBlank(message = "用户id不能为空") String id) {
        return userService.cancelDisableUser(id);
    }

    @PostMapping("/updatePassword")
    @Operation(summary = "更新用户密码")
    @Parameters({
            @Parameter(name = "oldPassword", description = "旧密码", required = true),
            @Parameter(name = "newPassword", description = "新密码", required = true),
            @Parameter(name = "confirmPassword", description = "确认密码", required = true)
    })
    public R<String> updatePassword(@RequestParam String oldPassword,
                                         @RequestParam String newPassword,
                                         @RequestParam String confirmPassword) {
        return userService.updatePassword(oldPassword, newPassword, confirmPassword);
    }

    @PostMapping("/list")
    @Operation(summary = "获取用户列表")
    public R<Page<UserDo>> getUserList(@Valid @RequestBody SelectUserListDto dto) {
        PageParam pageParam = BeanCopyUtils.copy(dto,new PageParam());
        Page<UserDo> page = userService.selectUserList(pageParam,dto);
        return R.ok(page);
    }

    @PostMapping("/exportList")
    @Operation(summary = "导出用户列表")
    public void exportUserList(@Valid @RequestBody SelectUserListDto dto) {
        Page<UserDo> page = userService.selectUserList(null,dto);
        List<UserDo> data = page.getRecords();
        try {
            final HttpServletResponse response = ServletUtils.getResponse();
            FileUtils.setAttachmentResponseHeader(response, "用户列表"+ DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)+".xls");
            EasyExcel.write(response.getOutputStream(),UserDo.class)
                    .excelType(ExcelTypeEnum.XLS)
                    //一定要设置true，否则写入结束时不会自动关闭文件流
                    .autoCloseStream(true)
                    .sheet("Sheet1")
                    .doWrite(data);
        }catch (Exception e){
            e.printStackTrace();
            R.serviceException("导出失败",e.getMessage());
        }
    }

    @PostMapping("/getUserById")
    @Operation(summary = "根据id获取用户信息")
    public R<GetUserByIdVo> getUserById(@RequestParam @NotBlank(message = "用户id不能为空") String id) {
        return userService.getUserById(id);
    }

    @PostMapping("/addUserToRedis")
    @Operation(summary = "添加用户到redis")
    public R<String> addUserToRedis() {
        return userService.addUserToRedis();
    }

    @PostMapping("/getUserListFromRedis")
    @Operation(summary = "从redis中获取用户列表")
    public R<List<UserDo>> getUserListFromRedis() {
        return userService.getUserListFromRedis();
    }

    @PostMapping("/getUserByIdFromRedis")
    @Operation(summary = "从redis中根据用户id获取用户信息")
    public R<UserDo> getUserByIdFromRedis(@Valid @NotBlank(message = "用户id不能为空") String id) {
        return userService.getUserByIdFromRedis(id);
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