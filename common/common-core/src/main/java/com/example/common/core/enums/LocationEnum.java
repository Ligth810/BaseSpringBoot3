package com.example.common.core.enums;

public enum LocationEnum {

    LOCATION("Location"),
    LOCATIONZDY("LocationZDY"),
    LOCATIONORIGINAL("LocationOriginal");

    private String key;
    LocationEnum(String key){this.key=key;}
    public String getKey() {
        return key;
    }
    public void setKey(String key) {
        this.key = key;
    }
}
