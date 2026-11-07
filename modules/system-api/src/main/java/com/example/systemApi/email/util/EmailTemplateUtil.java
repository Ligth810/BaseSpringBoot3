package com.example.systemApi.email.util;

import com.example.common.mail.constant.EmailBusinessType;
import com.example.common.core.enums.KeysEnum;

public class EmailTemplateUtil {

    /**
     * 构建邮件主题
     */
    public static String buildEmailSubject(String businessType) {
        switch (businessType) {
            case EmailBusinessType.USER_REGISTER:
                return "账号注册验证码";
            case EmailBusinessType.RESET_PASSWORD:
                return "密码重置验证码";
            case EmailBusinessType.USER_LOGIN:
                return "登录验证码";
            case EmailBusinessType.CHANGE_EMAIL:
                return "修改邮箱验证码";
            case EmailBusinessType.BIND_EMAIL:
                return "绑定邮箱验证码";
            case EmailBusinessType.UNBIND_EMAIL:
                return "解绑邮箱验证码";
            case EmailBusinessType.PAYMENT_VERIFY:
                return "支付验证码";
            case EmailBusinessType.IDENTITY_VERIFY:
                return "身份验证码";
            case EmailBusinessType.SECURITY_OPERATION:
                return "安全操作验证码";
            case EmailBusinessType.TEST:
                return "测试验证码";
            default:
                return "邮箱验证码";
        }
    }

    /**
     * 获取操作描述
     */
    public static String getOperationDescription(String businessType) {
        switch (businessType) {
            case EmailBusinessType.USER_REGISTER:
                return "账号注册";
            case EmailBusinessType.RESET_PASSWORD:
                return "密码重置";
            case EmailBusinessType.USER_LOGIN:
                return "登录验证";
            case EmailBusinessType.CHANGE_EMAIL:
                return "修改邮箱";
            case EmailBusinessType.BIND_EMAIL:
                return "绑定邮箱";
            case EmailBusinessType.UNBIND_EMAIL:
                return "解绑邮箱";
            case EmailBusinessType.PAYMENT_VERIFY:
                return "支付验证";
            case EmailBusinessType.IDENTITY_VERIFY:
                return "身份验证";
            case EmailBusinessType.SECURITY_OPERATION:
                return "安全操作";
            case EmailBusinessType.TEST:
                return "测试";
            default:
                return "邮箱验证";
        }
    }

    /**
     * 构建Redis Key
     * @param email 邮箱
     * @return Redis key
     */
    public static String buildKey(String email) {
        return KeysEnum.REDIS_KEY_PREFIX.getKey() + email;
    }

    /**
     * 构建频率限制的Redis Key
     * @param email 邮箱
     * @return Redis key
     */
    public static String buildFrequencyKey(String email) {
        return KeysEnum.REDIS_KEY_PREFIX.getKey() + "lock:" + email;
    }

    /**
     * 构建邮件内容
     */
    public static String buildEmailContent(String code, String businessType) {
        String operation = getOperationDescription(businessType);

        String emailTemplate = """
            <h2 style="margin: 5px 0px; ">
                <font color="#333333" style="line-height: 20px; ">
                    <font style="line-height: 22px; " size="4">
                        尊敬的用户：</font>
                </font>
            </h2>
            <p>您好！感谢您使用房价预测系统，您正在进行%s操作，验证码为：<font color="#ff8c00">%s</font>，有效期5分钟，请尽快填写验证码完成操作！</p><br>
            <div style="width:100%%;margin:0 auto;">
                <div style="padding:10px 10px 0;border-top:1px solid #ccc;color:#747474;margin-bottom:20px;line-height:1.3em;font-size:12px;">
                    <p>房价预测系统</p>
                    <p>联系我们：15078314216</p>
                    <br>
                    <p>此为系统邮件，请勿回复</p>
                </div>
            </div>
        """;
        return String.format(emailTemplate, operation, code, operation.toLowerCase(), code);
    }
}
