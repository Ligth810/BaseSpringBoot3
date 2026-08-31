package com.example.common.core.enums;

public enum AIChatEnum {

    SYSTEM("system"),
    USER("user");

    private String AIType;
    AIChatEnum(String AIType){this.AIType=AIType;}
    public String getAIType() {
        return AIType;
    }
    public void setAIType(String AIType) {
        this.AIType = AIType;
    }
}
