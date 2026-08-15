package com.example.common.saToken.utils;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.stp.StpUtil;
import com.example.common.core.enums.DeviceType;
import com.example.common.saToken.domain.LoginUserDO;


/**
 * 登录鉴权助手
 * <p>
 * user_type 为 用户类型 同一个用户表 可以有多种用户类型 例如 pc,app
 * deivce 为 设备类型 同一个用户类型 可以有 多种设备类型 例如 web,ios
 * 可以组成 用户类型与设备类型多对多的 权限灵活控制
 * <p>
 * 多用户体系 针对 多种用户类型 但权限控制不一致
 * 可以组成 多用户类型表与多设备类型 分别控制权限
 */
public class LoginHelper {

    public static final String LOGIN_USER_KEY = "loginUser";
    public static final String CLIENT_KEY = "clientid";

    public LoginHelper(){}

    /**
     * 登录系统
     *
     * @param loginUserDO 登录用户信息
     */
    public static void login(LoginUserDO loginUserDO) {
        SaHolder.getStorage().set(LOGIN_USER_KEY, loginUserDO);
        StpUtil.login(loginUserDO.getUsername());
        setLoginUser(loginUserDO);
    }

    /**
     * 登录系统 基于 设备类型
     * 针对相同用户体系不同设备
     *
     * @param loginUserDO 登录用户信息
     * @return
     */
    public static void loginByDevice(LoginUserDO loginUserDO, DeviceType deviceType) {
        SaHolder.getStorage().set(LOGIN_USER_KEY, loginUserDO);
        StpUtil.login(loginUserDO.getUsername(), deviceType.getDevice());
        setLoginUser(loginUserDO);
    }

    /**
     * 设置用户数据(多级缓存)
     */
    public static void setLoginUser(LoginUserDO loginUserDO) {
        SaHolder.getStorage().set(LOGIN_USER_KEY, loginUserDO);
        StpUtil.getTokenSession().set(LOGIN_USER_KEY, loginUserDO);
    }

    /**
     * 获取用户(多级缓存)
     */
    public static LoginUserDO getLoginUser() {
        LoginUserDO loginUserDO = (LoginUserDO) SaHolder.getStorage().get(LOGIN_USER_KEY);
        if (loginUserDO != null) {
            return loginUserDO;
        }
        StpUtil.checkLogin();
        loginUserDO = (LoginUserDO) StpUtil.getTokenSession().get(LOGIN_USER_KEY);
        SaHolder.getStorage().set(LOGIN_USER_KEY, loginUserDO);
        return loginUserDO;
    }

    /**
     * 获取用户账户
     */
    public static String getUsername() {
        return getLoginUser().getUsername();
    }

    /**
     * 获取用户名称
     */
    public static String getName() {
        return getLoginUser().getName();
    }

    /**
     * 获取登录设备类型
     */
    public static DeviceType getLoginDeviceType() {
        LoginUserDO loginUserDO = getLoginUser();
        return loginUserDO.getLoginDeviceType();
    }
}