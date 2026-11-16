package com.example.user.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.domain.R;
import com.example.common.core.enums.MsgEnum;
import com.example.common.core.utils.ServletUtils;
import com.example.common.file.FileUtils;
import com.example.common.idempotent.annotation.RepeatSubmit;
import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.common.ratelimiter.annotation.RateLimiter;
import com.example.common.ratelimiter.enums.LimitType;
import com.example.common.satoken.domain.LoginUserDO;
import com.example.common.core.utils.BeanCopyUtils;
import com.example.user.entity.UserEntity;
import com.example.user.bo.user.SelectUserListBo;
import com.example.user.bo.user.UpdateInfoBo;
import com.example.user.bo.user.UserRegisterBo;
import com.example.user.vo.user.GetUserByIdVo;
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
    @Log(title = "用户注册", businessType = BusinessType.INSERT)
    public R<String> register(@Valid @RequestBody UserRegisterBo dto) {
        return userService.register(dto);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出")
    @Log(title = "用户登出", businessType = BusinessType.LOGOUT)
    public R<String> logout() {
        if (StpUtil.isLogin()) {
            StpUtil.logout(StpUtil.getLoginId());//删除当前登录人的所有有效token
            return R.ok(MsgEnum.LOGOUT_SUCCESS.getMsg());
        }
        return R.fail("用户未登录");
    }

    @PostMapping("/info")
    @Operation(summary = "获取用户信息")
    @RepeatSubmit
    @Log(title = "获取用户信息", businessType = BusinessType.OTHER)
    public R<LoginUserDO> getUserInfo() {
        return userService.getUserInfo();
    }

    @PostMapping("/disableUser")
    @Operation(summary = "禁用用户")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    @Log(title = "禁用用户", businessType = BusinessType.UPDATE)
    public R<String> disableUser(@Valid @NotBlank(message = "用户id不能为空") String id) {
        return userService.disableUser(id);
    }

    @PostMapping("/cancelDisableUser")
    @Operation(summary = "取消禁用用户")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    @Log(title = "取消禁用用户", businessType = BusinessType.UPDATE)
    public R<String> cancelDisableUser(@Valid @NotBlank(message = "用户id不能为空") String id) {
        return userService.cancelDisableUser(id);
    }

    @PostMapping("/updatePassword")
    @Operation(summary = "更新用户密码")
    @Parameters({
            @Parameter(name = "oldPassword", description = "旧密码", required = true),
            @Parameter(name = "newPassword", description = "新密码", required = true),
            @Parameter(name = "confirmPassword", description = "确认密码", required = true)
    })
    @Log(title = "更新用户密码", businessType = BusinessType.UPDATE)
    public R<String> updatePassword(String oldPassword, String newPassword, String confirmPassword) {
        return userService.updatePassword(oldPassword, newPassword, confirmPassword);
    }

    @PostMapping("/list")
    @Operation(summary = "获取用户列表")
    @Log(title = "获取用户列表", businessType = BusinessType.OTHER)
    @RateLimiter(time = 2, count = 1, limitType = LimitType.IP)
    public R<Page<UserEntity>> getUserList(@Valid @RequestBody SelectUserListBo dto) {
        PageParam pageParam = BeanCopyUtils.copy(dto,new PageParam());
        Page<UserEntity> page = userService.selectUserList(pageParam,dto);
        return R.ok(page);
    }

    @PostMapping("/exportList")
    @Operation(summary = "导出用户列表")
    @Log(title = "导出用户列表", businessType = BusinessType.OTHER)
    public void exportUserList(@Valid @RequestBody SelectUserListBo dto) {
        Page<UserEntity> page = userService.selectUserList(null,dto);
        List<UserEntity> data = page.getRecords();
        try {
            final HttpServletResponse response = ServletUtils.getResponse();
            FileUtils.setAttachmentResponseHeader(response, "用户列表"+ DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)+".xls");
            EasyExcel.write(response.getOutputStream(),UserEntity.class)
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
    @Log(title = "根据id获取用户信息", businessType = BusinessType.OTHER)
    public R<GetUserByIdVo> getUserById(@Valid @NotBlank(message = "用户id不能为空") String id) {
        return userService.getUserById(id);
    }

    @PostMapping("/addUserToRedis")
    @Operation(summary = "添加用户到redis")
    @Log(title = "添加用户到redis", businessType = BusinessType.OTHER)
    public R<String> addUserToRedis() {
        return userService.addUserToRedis();
    }

    @PostMapping("/getUserListFromRedis")
    @Operation(summary = "从redis中获取用户列表")
    @Log(title = "从redis中获取用户列表", businessType = BusinessType.OTHER)
    public R<List<UserEntity>> getUserListFromRedis() {
        return userService.getUserListFromRedis();
    }

    @PostMapping("/getUserByIdFromRedis")
    @Operation(summary = "从redis中根据用户id获取用户信息")
    @Log(title = "从redis中根据用户id获取用户信息", businessType = BusinessType.OTHER)
    public R<UserEntity> getUserByIdFromRedis(@Valid @NotBlank(message = "用户id不能为空") String id) {
        return userService.getUserByIdFromRedis(id);
    }

    @PostMapping("/updateInfo")
    @Operation(summary = "更新用户信息")
    @Log(title = "更新用户信息", businessType = BusinessType.UPDATE)
    public R<String> updateInfo(@Valid @RequestBody UpdateInfoBo dto) {
        return userService.updateUserInfo(dto);
    }
}