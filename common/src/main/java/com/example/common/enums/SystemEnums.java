package com.example.common.enums;

public enum SystemEnums {

    DISABLE_USER_SUCCESS("禁用用户成功"),
    DISABLE_USER_FAIL("禁用用户失败"),
    ENABLE_USER_FAIL("启用用户失败"),
    ENABLE_USER_SUCCESS("启用用户成功"),
    NO_PERMISSION_ERROR("您没有权限"),
    PASSWORD_NOT_SAME_ERROR("两次输入的新密码不一致"),
    OLD_PASSWORD_ERROR("原密码错误"),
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
