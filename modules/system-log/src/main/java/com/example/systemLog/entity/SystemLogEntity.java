package com.example.systemLog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "system_log" )
@Schema(description = "操作日志记录表")
public class SystemLogEntity implements Serializable {

    private static final long serialVersionUID = 167812098566120579L;

    /**
     * 日志主键
     */
    @Schema(description = "日志主键",name="id",implementation = Long.class)
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 用户id
     */
    @Schema(description = "用户id",name="userId",implementation = Long.class)
    private Long userId;
    /**
     * 用户名
     */
    @Schema(description = "用户名",name="username",implementation = String.class)
    private String username;
    /**
     * 用户级别
     */
    @Schema(description = "用户级别",name="userTypeDm",implementation = Long.class)
    private Long userTypeDm;
    /**
     * 操作模块
     */
    @Schema(description = "操作模块",name="title",implementation = String.class)
    private String title;
    /**
     * 业务类型
     */
    @Schema(description = "业务类型",name="businessType",implementation = Integer.class)
    private Integer businessType;
    /**
     * 请求方法
     */
    @Schema(description = "请求方法",name="method",implementation = String.class)
    private String method;
    /**
     * 请求方式
     */
    @Schema(description = "请求方式",name="requestMethod",implementation = String.class)
    private String requestMethod;
    /**
     * 操作类别（0其它 1后台用户 2手机端用户）
     */
    @Schema(description = "操作类别（0其它 1后台用户 2手机端用户）",name="operatorType",implementation = Integer.class)
    private Integer operatorType;
    /**
     * 请求url
     */
    @Schema(description = "请求url",name="url",implementation = String.class)
    private String url;
    /**
     * 操作地址
     */
    @Schema(description = "操作地址",name="ip",implementation = String.class)
    private String ip;
    /**
     * 操作地点
     */
    @Schema(description = "操作地点",name="location",implementation = String.class)
    private String location;
    /**
     * 请求参数
     */
    @Schema(description = "请求参数",name="param",implementation = String.class)
    private String param;
    /**
     * 返回参数
     */
    @Schema(description = "返回参数",name="jsonResult",implementation = String.class)
    private String jsonResult;
    /**
     * 操作状态（0正常 1异常）
     */
    @Schema(description = "操作状态（0正常 1异常）",name="status",implementation = Integer.class)
    private Integer status;
    /**
     * 错误消息
     */
    @Schema(description = "错误消息",name="errorMsg",implementation = String.class)
    private String errorMsg;
    /**
     * 操作时间
     */
    @Schema(description = "操作时间",name="time",implementation = LocalDateTime.class)
    private LocalDateTime time;
    /**
     * 消耗时间
     */
    @Schema(description = "消耗时间",name="costTime",implementation = Long.class)
    private Long costTime;
    /**
     * 日志级别
     */
    @Schema(description = "日志级别",name="rate",implementation = String.class)
    private String rate;
}
