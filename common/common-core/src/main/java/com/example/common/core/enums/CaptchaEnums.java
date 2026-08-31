package com.example.common.core.enums;

public enum CaptchaEnums {

    EXPIRED("验证码已过期"),
    ERROR("验证码错误");

    private String msg;

    CaptchaEnums(String msg){this.msg=msg;}

    public String getMsg() {
        return msg;
    }
    public void setMsg(String msg) {
        this.msg = msg;
    }
}
