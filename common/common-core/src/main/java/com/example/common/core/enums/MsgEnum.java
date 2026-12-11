package com.example.common.core.enums;

public enum MsgEnum {

    LOGIN_SUCCESS("登录成功！"),
    LOGIN_SUCCESS_MSG("，欢迎登录Base管理系统！"),
    KICKOUT_MSG("，您的账号已被管理员踢下线！"),
    LOGOUT_SUCCESS("退出登录成功！"),
    QUERY_SUCCESS("查询成功！"),
    SAVE_SUCCESS("保存成功！"),
    DELETE_SUCCESS("删除成功！"),
    OPRATE_SUCCESS("操作成功！"),
    OPRATE_FAIL("操作失败！"),
    ADD_SUCCESS("添加成功！"),
    UPDATE_SUCCESS("修改成功！"),
    UPDATEPASSWORD_SUCCESS("密码修改成功，请重新登录！"),
    UPLOAD_SUCCESS("上传成功！"),
    SYSTEM_ERROR("系统错误，操作失败！"),
    NOUSER_ERROR("用户不存在！"),
    NOLOGIN_ERROR("用户未登录！"),
    PARAM_ERROR("非法参数！");

    private String msg;

    MsgEnum(String msg){this.msg=msg;}

    public String getMsg() {
        return msg;
    }
    public void setMsg(String msg) {
        this.msg = msg;
    }
}
