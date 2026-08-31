package com.example.user.pojo.vo.user;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.Date;

@Data
@TableName("user")
@NoArgsConstructor
@AllArgsConstructor
public class GetUserByIdVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "用户名")
    private String username;
    @Schema(description = "昵称")
    private String name;
    @Schema(description = "性别")
    private Long sex;
    @Schema(description = "手机号")
    private String phone;
    @Schema(description = "地址")
    private String address;
    @Schema(description = "邮箱")
    private String email;
    @Schema(description = "个人介绍")
    private String presentation;
    @Schema(description = "最后登录时间")
    private Date lastLoginTime;
    @Schema(description = "用户类型名称")
    private String userTypeName;
    @Schema(description = "用户头像")
    private String userPic;
    @Schema(description = "生日")
    private String birthday;
}
