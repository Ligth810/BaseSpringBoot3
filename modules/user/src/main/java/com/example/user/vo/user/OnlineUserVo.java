package com.example.user.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "在线用户Vo")
public class OnlineUserVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "会话token，用于按会话精确踢人")
    private String tokenValue;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String name;

    @Schema(description = "用户级别")
    private Long userTypeDm;

    @Schema(description = "用户类型名称")
    private String userTypeName;

    @Schema(description = "登录设备")
    private String loginDeviceType;

    @Schema(description = "最后登录时间")
    private String lastLoginTime;
}
