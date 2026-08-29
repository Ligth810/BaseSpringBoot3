package com.example.common.log.enums;

/**
 * 日志级别
 **/
public enum LogTypeEnum {
    /**
     * 登录日志
     **/
    LOGIN("login"),
    /**
     * 系统日志
     **/
    SYSTEM("system"),
    /**
     * 预测日志
     **/
    PREDICT("predict");

    private String type;
    LogTypeEnum(String type) {
        this.type = type;
    }
    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }
}