package com.example.common.core.enums;

public enum KeysEnum {

    PREFIX_VERIFICATION_CODE("auth:verification:code:","验证码存储"),

    PREFIX_VERIFICATION_CODE_FREQUENCY("auth:verification:freq:","验证码频率"),

    LOGIN_FAIL_KEY("login:fail:","登录失败次数"),

    LOCKED("locked","锁定"),

    CAPTCHA("captcha:","验证码"),

    LOGIN_LOCK_KEY("login:lock:","登录锁定键"),

    LOGIN_FAIL_PHONE_KEY("login:fail:phone:","登录失败次数-手机号"),

    REDIS_KEY_PREFIX("email:code:","邮箱验证码"),

    USER_BLOOM_FILTER("user:","用户布隆过滤器");

    private String key;
    private String msg;

    KeysEnum(String key, String msg) {
        this.key = key;
        this.msg = msg;
    }
    public String getKey() {
        return key;
    }
    public String getMsg() {
        return msg;
    }
}
