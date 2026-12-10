package com.example.user.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.domain.R;
import com.example.common.core.enums.MsgEnum;
import com.example.common.core.utils.ServletUtils;
import com.example.common.file.FileUtils;
import com.example.common.idempotent.annotation.RepeatSubmit;
import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.log.enums.LogRateEnum;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.common.satoken.domain.LoginUserDO;
import com.example.common.core.utils.BeanCopyUtils;
import com.example.user.bo.user.*;
import com.example.user.vo.user.GetUserByIdVo;
import com.example.user.service.UserService;
import com.example.user.vo.user.GetUserListVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.URL;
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

    @PostMapping("/getUserList")
    @Operation(summary = "获取用户列表")
    @Log(title = "用户管理", businessType = BusinessType.SELECT,logRate= LogRateEnum.INFO,isSaveResponseData = false)
    public R<Page<GetUserListVo>> getUserList(@Valid @RequestBody GetUserListBo bo) {
        PageParam pageParam= BeanCopyUtils.copy(bo, new PageParam());
        Page<GetUserListVo> page = userService.getUserList(pageParam, bo);
        return R.ok(page);
    }

    @PostMapping("/exportUserList")
    @Operation(summary = "导出用户列表")
    @Log(title = "用户管理", businessType = BusinessType.EXPORT,logRate= LogRateEnum.INFO,isSaveResponseData = false)
    public void exportUserList(@Valid @RequestBody GetUserListBo bo) {
        Page<GetUserListVo> page = userService.getUserList(null, bo);
        List<GetUserListVo> data = page.getRecords();
        try {
            final HttpServletResponse response = ServletUtils.getResponse();
            FileUtils.setAttachmentResponseHeader(response, "用户列表" + DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN) + ".csv");
            EasyExcel.write(response.getOutputStream(), GetUserListVo.class)
                    .excelType(ExcelTypeEnum.CSV)
                    //一定要设置true，否则写入结束时不会自动关闭文件流
                    .autoCloseStream(true)
                    .sheet("Sheet1")
                    .doWrite(data);
        }catch (Exception e){
            e.printStackTrace();
            R.fail("导出失败",e.getMessage());
        }
    }

    @PostMapping("/getUserRecycleList")
    @Operation(summary = "获取用户回收站列表")
    @Log(title = "用户管理", businessType = BusinessType.SELECT,logRate= LogRateEnum.INFO,isSaveResponseData = false)
    public R<IPage<GetUserListVo>> getUserRecycleList(@Valid @RequestBody GetUserListBo bo) {
        PageParam pageParam= BeanCopyUtils.copy(bo, new PageParam());
        IPage<GetUserListVo> page = userService.getUserRecycleList(pageParam, bo);
        return R.ok(page);
    }

    @RepeatSubmit
    @PostMapping("/register")
    @Operation(summary = "用户注册")
    @Log(title = "用户管理", businessType = BusinessType.INSERT,logRate= LogRateEnum.WARN)
    public R<String> register(@Valid @RequestBody UserRegisterBo bo) {
        return userService.register(bo);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出")
    @Log(title = "用户管理", businessType = BusinessType.LOGOUT,logRate= LogRateEnum.WARN)
    public R<String> logout() {
        if (StpUtil.isLogin()) {
            StpUtil.logout(StpUtil.getLoginId());//删除当前登录人的所有有效token
            return R.ok(MsgEnum.LOGOUT_SUCCESS.getMsg());
        }
        return R.fail("用户未登录");
    }

    @PostMapping("/info")
    @Operation(summary = "获取用户信息")
    @Log(title = "用户管理", businessType = BusinessType.SELECT,logRate= LogRateEnum.INFO)
    public R<LoginUserDO> getUserInfo() {
        return userService.getUserInfo();
    }

    @PostMapping("/updatePassword")
    @Operation(summary = "更新用户密码")
    @Parameters({
            @Parameter(name = "oldPassword", description = "旧密码", required = true),
            @Parameter(name = "newPassword", description = "新密码", required = true),
            @Parameter(name = "confirmPassword", description = "确认密码", required = true)
    })
    @Log(title = "用户管理", businessType = BusinessType.UPDATE,logRate= LogRateEnum.WARN)
    public R<String> updatePassword(String oldPassword, String newPassword, String confirmPassword) {
        return userService.updatePassword(oldPassword, newPassword, confirmPassword);
    }

    @PostMapping("/getUserById")
    @Operation(summary = "根据id获取用户信息")
    @Log(title = "用户管理", businessType = BusinessType.SELECT,logRate= LogRateEnum.INFO)
    public R<GetUserByIdVo> getUserById(@Valid @NotNull(message = "用户id不能为空") Long id) {
        return userService.getUserById(id);
    }

    @PostMapping("/updateInfo")
    @Operation(summary = "更新用户信息")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE,logRate= LogRateEnum.WARN)
    public R<String> updateInfo(@Valid @RequestBody UpdateInfoBo dto) {
        return userService.updateUserInfo(dto);
    }

    @PostMapping("/deleteUserByAdmin")
    @Operation(summary = "超级管理员删除用户")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    @Log(title = "用户管理", businessType = BusinessType.DELETE,logRate= LogRateEnum.WARN)
    public R<String> deleteUserByAdmin(@RequestParam @NotBlank(message = "用户id不能为空") String id) {
        return userService.deleteUserByAdmin(id);
    }

    @PostMapping("/recoverUserByAdmin")
    @Operation(summary = "超级管理员恢复用户")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    @Log(title = "用户管理", businessType = BusinessType.UPDATE,logRate= LogRateEnum.WARN)
    public R<String> recoverUserByAdmin(@RequestParam @NotBlank(message = "用户id不能为空") String id) {
        return userService.recoverUserByAdmin(id);
    }

    @PostMapping("/deleteUser")
    @Operation(summary = "管理员删除用户")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    @Log(title = "用户管理", businessType = BusinessType.DELETE,logRate= LogRateEnum.WARN)
    public R<String> deleteUser(@RequestParam @NotBlank(message = "用户id不能为空") String id) {
        return userService.deleteUser(id);
    }

    @PostMapping("/deleteUsersByAdmin")
    @Operation(summary = "超级管理员批量删除用户")
    @Log(title = "用户管理", businessType = BusinessType.DELETE,logRate= LogRateEnum.WARN)
    public R<String> deleteUsersByAdmin(@RequestBody @NotEmpty(message = "用户id不能为空") List<String> ids) {
        return userService.deleteUsersByAdmin(ids);
    }

    @PostMapping("/recoverUsersByAdmin")
    @Operation(summary = "超级管理员批量恢复用户")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE,logRate= LogRateEnum.WARN)
    public R<String> recoverUsersByAdmin(@RequestBody @NotEmpty(message = "用户id不能为空") List<String> ids) {
        return userService.recoverUsersByAdmin(ids);
    }

    @PostMapping("/deleteUsers")
    @Operation(summary = "管理员批量删除用户")
    @Log(title = "用户管理", businessType = BusinessType.DELETE,logRate= LogRateEnum.WARN)
    public R<String> deleteUsers(@RequestBody @NotEmpty(message = "用户id不能为空") List<String> ids) {
        return userService.deleteUsers(ids);
    }

    @PostMapping("/updateAvatar")
    @Operation(summary = "更新用户头像")
    @Parameters({
            @Parameter(name = "avatarUrl", description = "头像url")
    })
    @Log(title = "用户管理", businessType = BusinessType.UPDATE,logRate= LogRateEnum.WARN)
    public R<String> updateAvatar(@RequestParam @URL String avatarUrl){
        userService.updateAvatar(avatarUrl);
        return R.ok("更新用户头像成功");
    }
    @PostMapping("/addSystemAdmin")
    @Operation(summary = "超级管理员设置系统管理员")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    @Log(title = "用户管理", businessType = BusinessType.UPDATE,logRate= LogRateEnum.WARN)
    public R<String> addSystemAdmin(@RequestParam @NotBlank(message = "用户id不能为空") String id) {
        return userService.addSystemAdmin(id);
    }

    @PostMapping("/removeSystemAdmin")
    @Operation(summary = "超级管理员撤销系统管理员")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    @Log(title = "用户管理", businessType = BusinessType.UPDATE,logRate= LogRateEnum.WARN)
    public R<String> removeSystemAdmin(@RequestParam @NotBlank(message = "用户id不能为空") String id) {
        return userService.removeSystemAdmin(id);
    }

    @PostMapping("/reset-login-failure")
    @Operation(summary ="清除登录时间限制")
    @Parameters({
            @Parameter(name = "username", description = "用户名")
    })
    @Log(title = "用户管理", businessType = BusinessType.UPDATE,logRate= LogRateEnum.WARN)
    public R<String> resetLoginFailure(@Valid @NotBlank(message = "用户名不能为空") String username) {
        return userService.resetLoginFailure(username);
    }

    @PostMapping("/addUser")
    @Operation(summary = "添加用户")
    @Log(title = "用户管理", businessType = BusinessType.INSERT,logRate= LogRateEnum.WARN)
    public R<String> addUser(@Valid @RequestBody AddUserBo bo) {
        return userService.addUser(bo);
    }

    @PostMapping("/resetUserPassword")
    @Operation(summary = "重置用户密码")
    @Parameters({
            @Parameter(name = "username", description = "用户名")
    })
    @Log(title = "用户管理", businessType = BusinessType.UPDATE,logRate= LogRateEnum.WARN)
    public R<String> resetUserPassword(@Valid @NotBlank(message = "用户名不能为空") String username) {
        return userService.resetUserPassword(username);
    }

    @PostMapping("/disableUser")
    @Operation(summary = "禁用用户")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    @Log(title = "用户管理", businessType = BusinessType.UPDATE,logRate= LogRateEnum.WARN)
    public R<String> disableUser(@Valid @NotNull(message = "用户id不能为空") Long id) {
        return userService.disableUser(id);
    }

    @PostMapping("/cancelDisableUser")
    @Operation(summary = "取消禁用用户")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    @Log(title = "用户管理", businessType = BusinessType.UPDATE,logRate= LogRateEnum.WARN)
    public R<String> cancelDisableUser(@Valid @NotNull(message = "用户id不能为空") Long id) {
        return userService.cancelDisableUser(id);
    }

    @PostMapping("/deleteByPassword")
    @Operation(summary = "密码注销账号")
    @Parameters({
            @Parameter(name = "password", description = "密码"),
            @Parameter(name = "code", description = "验证码")
    })
    @Log(title = "用户管理", businessType = BusinessType.DELETE,logRate= LogRateEnum.WARN)
    public R<String> deleteUser(@Valid @NotBlank(message = "请输入密码") String password,
                                @Valid @NotBlank(message = "请输入验证码") String captcha,
                                String captchaKey,
                                @RequestHeader("Authorization") String token) {
        return userService.deleteByPassword(password, captcha, captchaKey, token);
    }

    @PostMapping("/deleteByPhone")
    @Operation(summary = "手机注销账号")
    @Parameters({
            @Parameter(name = "phone", description = "手机号"),
            @Parameter(name = "code", description = "验证码")
    })
    @Log(title = "用户管理", businessType = BusinessType.DELETE,logRate= LogRateEnum.WARN)
    public R<String> deleteUserByPhone(@Valid @NotBlank(message = "请输入手机号") String phone,
                                            @Valid @NotBlank(message = "请输入验证码") String captcha,
                                            @RequestHeader("Authorization") String token) {
        return userService.deleteByPhone(phone, captcha, token);
    }

    @PostMapping("/changeEmail")
    @Operation(summary = "修改邮箱", description = "修改邮箱")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE,logRate= LogRateEnum.WARN)
    public R<String> changeEmail(String email, String code) {
        return userService.changeEmail(email, code);
    }

    @PostMapping("/deleteEmail")
    @Operation(summary = "解绑邮箱", description = "解绑邮箱")
    @Log(title = "用户管理", businessType = BusinessType.DELETE,logRate= LogRateEnum.WARN)
    public R<String> deleteEmail(String email, String code) {
        return userService.deleteEmail(email, code);
    }

    @PostMapping("/emailResetPassword")
    @Operation(summary = "重置密码", description = "重置密码")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE,logRate= LogRateEnum.WARN)
    public R<String> emailResetPassword(@Valid @RequestBody EmailResetPasswordBo bo) {
        return userService.emailResetPassword(bo);
    }

    @PostMapping("/bindPhone")
    @Operation(summary = "绑定手机号")
    @Log(title = "用户管理", businessType = BusinessType.INSERT,logRate= LogRateEnum.WARN)
    public R<String> bindPhone(@Valid @RequestBody BindPhoneBo bo) {
        return userService.bindPhone(bo);
    }

    @PostMapping("/unbindPhone")
    @Operation(summary = "解绑手机号")
    @Log(title = "用户管理", businessType = BusinessType.DELETE,logRate= LogRateEnum.WARN)
    public R<String> unbindPhone(@Valid @RequestBody UnbindPhoneBo bo) {
        return userService.unbindPhone(bo);
    }

    @PostMapping("/phoneResetPassword")
    @Operation(summary = "重置密码")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE,logRate= LogRateEnum.WARN)
    public R<String> phoneResetPassword(@Valid @RequestBody PhoneResetPasswordBo bo) {
        return userService.phoneResetPassword(bo);
    }
}