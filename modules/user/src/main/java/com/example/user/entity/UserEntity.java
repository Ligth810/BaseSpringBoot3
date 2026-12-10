package com.example.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "user" )
@Schema(description = "用户表")
public class UserEntity implements Serializable {

    private static final long serialVersionUID = -98829611277953491L;
    
    /**
     * 用户ID
     */
    @Schema(description = "用户ID",name="id",implementation = Long.class)
    @TableId(type = IdType.ASSIGN_ID)//    @TableId(type = IdType.ASSIGN_ID) -ASSIGN_UUID //mybatis-plus ID自动生成策略
    private Long id;
    /**
     * 用户名
     */
    @Schema(description = "用户名",name="username",implementation = String.class)
    private String username;
    /**
     * 姓名
     */
    @Schema(description = "姓名",name="name",implementation = String.class)
    private String name;
    /**
     * 密码
     */
    @Schema(description = "密码",name="password",implementation = String.class)
    private String password;
    /**
     * 性别
     */
    @Schema(description = "性别",name="sex",implementation = Long.class)
    private Long sex;
    /**
     * 手机号
     */
    @Schema(description = "手机号",name="phone",implementation = String.class)
    private String phone;
    /**
     * 地址
     */
    @Schema(description = "地址",name="address",implementation = String.class)
    private String address;
    /**
     * 邮箱
     */
    @Schema(description = "邮箱",name="email",implementation = String.class)
    private String email;
    /**
     * 个人介绍
     */
    @Schema(description = "个人介绍",name="presentation",implementation = String.class)
    private String presentation;
    /**
     * 最后登录时间
     */
    @Schema(description = "最后登录时间",name="lastLoginTime",implementation = String.class)
    private String lastLoginTime;
    /**
     * 创建时间
     */
    @Schema(description = "创建时间",name="createTime",implementation = String.class)
    private String createTime;
    /**
     * 更新时间
     */
    @Schema(description = "更新时间",name="updateTime",implementation = String.class)
    private String updateTime;
    /**
     * 是否禁用，0为否，1为是
     */
    @Schema(description = "是否禁用，0为否，1为是",name="disable",implementation = Long.class)
    private Long disable;
    /**
     * 用户类型代码
     */
    @Schema(description = "用户类型代码",name="userTypeDm",implementation = Long.class)
    private Long userTypeDm;
    /**
     * 用户类型名称
     */
    @Schema(description = "用户类型名称",name="userTypeName",implementation = String.class)
    private String userTypeName;
    /**
     * 用户头像
     */
    @Schema(description = "用户头像",name="userPic",implementation = String.class)
    private String userPic;
    /**
     * 生日
     */
    @Schema(description = "生日",name="birthday",implementation = String.class)
    private String birthday;
    /**
     * 逻辑删除标识，0未删除，1已删除
     */
    @Schema(description = "逻辑删除标识，0未删除，1已删除",name="deleted",implementation = Long.class)
    private Long deleted;
}