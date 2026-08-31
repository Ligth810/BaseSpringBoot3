package com.example.common.core.enums;

public enum SystemEnums {

    DISABLE_USER_SUCCESS("禁用用户成功"),
    DISABLE_USER_FAIL("禁用用户失败"),
    ENABLE_USER_FAIL("启用用户失败"),
    ENABLE_USER_SUCCESS("启用用户成功"),
    GET_LOCK_SUCCESS("获取锁成功"),
    GET_LOCK_FAIL("获取锁失败"),
    UPDATE_USERINFO_SUCCESS("用户信息更新成功"),
    NO_PERMISSION_ERROR("您没有权限"),
    PASSWORD_NOT_SAME_ERROR("两次输入的新密码不一致"),
    ACCOUNT_EXCEPTION_ERROR("您的账号存在异常，请联系管理员!"),
    OLD_PASSWORD_ERROR("原密码错误"),
    USERNAME_PASSWORD_ERROR("用户名或密码错误"),
    PHONE_NOT_BIND_ERROR("该手机号尚未绑定账号"),
    PASSWORD_ERROR_TOO_MANY_TIMES("密码错误次数过多，账号已被锁定15分钟"),
    SMS_CODE_ERROR_TOO_MANY_TIMES("验证码错误次数过多，账号已被锁定15分钟"),
    SMS_CODE_ERROR("验证码错误或手机号未注册"),
    NOUSER_ERROR("用户不存在！");

    private String msg;

    SystemEnums(String msg){this.msg=msg;}

    public String getMsg() {
        return msg;
    }
    public void setMsg(String msg) {
        this.msg = msg;
    }
}
