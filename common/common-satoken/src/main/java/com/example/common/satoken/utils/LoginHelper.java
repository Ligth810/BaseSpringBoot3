package com.example.common.satoken.utils;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.convert.Convert;
import com.example.common.core.enums.DeviceType;
import com.example.common.satoken.domain.LoginUserDO;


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

//
//    /**
//     * 获取当前 Token 对应的登录用户信息。
//     *
//     * @return 登录用户
//     */
//    public static <T extends LoginUserDO> T getLoginUser() {
//        try {
//            return getLoginUser(StpUtil.getTokenSession());
//        } catch (NotLoginException e) {
//            return null;
//        }
//    }
//
//    /**
//     * 根据指定 Token 获取登录用户信息。
//     *
//     * @param token Token
//     * @return 登录用户
//     */
//    public static <T extends LoginUserDO> T getLoginUser(String token) {
//        if (StringUtils.isBlank(token)) {
//            return null;
//        }
//        SaSession session;
//        try {
//            session = StpUtil.getTokenSessionByToken(token);
//        } catch (NotLoginException e) {
//            return null;
//        }
//        return getLoginUser(session);
//    }
//
//    /**
//     * 从会话中读取登录用户。
//     *
//     * @param session 登录会话
//     * @return 登录用户
//     */
//    @SuppressWarnings("unchecked")
//    private static <T extends LoginUserDO> T getLoginUser(SaSession session) {
//        if (ObjectUtil.isNull(session)) {
//            return null;
//        }
//        return (T) session.get(LOGIN_USER_KEY);
//    }

    /**
     * 获取当前登录用户 ID。
     *
     * @return 用户 ID
     */
    public static Long getUserId() {
        return Convert.toLong(getExtra());
    }

    /**
     * 获取当前登录用户 ID 字符串。
     *
     * @return 用户 ID 字符串
     */
    public static String getUserIdStr() {
        return Convert.toStr(getExtra());
    }

    /**
     * 获取当前 Token 的扩展信息
     *
     * @return 对应的扩展数据
     */
    private static Object getExtra() {
        try {
            LoginUserDO loginUser = LoginHelper.getLoginUser();
            return loginUser.getId();
        } catch (Exception e) {
            return null;
        }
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
     * 检查当前用户是否已登录
     *
     * @return 是否已登录
     */
    public static boolean isLogin() {
        return StpUtil.isLogin();
    }

    /**
     * 获取登录设备类型
     */
    public static DeviceType getLoginDeviceType() {
        LoginUserDO loginUserDO = getLoginUser();
        return loginUserDO.getLoginDeviceType();
    }
}