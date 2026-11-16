package com.example.common.core.enums;

public enum LocationMsgEnum {

    IPDW_OK("获取IP定位信息成功！"),
    IPDW_ERROR("获取IP定位信息失败！");

    private String msg;

    LocationMsgEnum(String msg){this.msg=msg;}

    public String getMsg() {
        return msg;
    }
    public void setMsg(String msg) {
        this.msg = msg;
    }
}
