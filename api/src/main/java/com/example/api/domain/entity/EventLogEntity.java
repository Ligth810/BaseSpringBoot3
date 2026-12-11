package com.example.api.domain.entity;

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
@TableName(value = "event_log" )
@Schema(description = "系统日志表")
public class EventLogEntity implements Serializable {

    private static final long serialVersionUID = 705951048249118312L;

    /**
     * 日志ID
     */
    @Schema(description = "日志ID",name="id",implementation = Long.class)
    @TableId(type = IdType.ASSIGN_ID)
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
     * 类型
     */
    @Schema(description = "类型",name="type",implementation = String.class)
    private String type;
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
     * 时间
     */
    @Schema(description = "时间",name="time",implementation = LocalDateTime.class)
    private LocalDateTime time;
    /**
     * 事件内容
     */
    @Schema(description = "事件内容",name="event",implementation = String.class)
    private String event;
    /**
     * 级别
     */
    @Schema(description = "级别",name="rate",implementation = String.class)
    private String rate;
}

