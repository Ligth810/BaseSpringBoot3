package com.example.systemApi.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "sys_message" )
@Schema(description = "消息记录表")
public class SysMessage implements Serializable {

    private static final long serialVersionUID = 718141654520302942L;

    /**
     * 消息ID
     */
    @Schema(description = "消息ID",name="messageId",implementation = Long.class)
    @TableId(value = "message_id")
    private Long messageId;
    /**
     * 消息分组(system/notice/workflow)
     */
    @Schema(description = "消息分组(system/notice/workflow)",name="category",implementation = String.class)
    private String category;
    /**
     * 消息类型
     */
    @Schema(description = "消息类型",name="type",implementation = String.class)
    private String type;
    /**
     * 消息来源
     */
    @Schema(description = "消息来源",name="source",implementation = String.class)
    private String source;
    /**
     * 标题
     */
    @Schema(description = "标题",name="title",implementation = String.class)
    private String title;
    /**
     * 摘要消息
     */
    @Schema(description = "摘要消息",name="message",implementation = String.class)
    private String message;
    /**
     * 详细内容
     */
    @Schema(description = "详细内容",name="content",implementation = String.class)
    private String content;
    /**
     * 扩展数据JSON
     */
    @Schema(description = "扩展数据JSON",name="dataJson",implementation = String.class)
    private String dataJson;
    /**
     * 前端跳转路径
     */
    @Schema(description = "前端跳转路径",name="path",implementation = String.class)
    private String path;
    /**
     * 目标用户ID串，0表示全局
     */
    @Schema(description = "目标用户ID串，0表示全局",name="sendUserIds",implementation = String.class)
    private String sendUserIds;
    /**
     * 创建者
     */
    @Schema(description = "创建者",name="createBy",implementation = Long.class)
    @TableField(fill = FieldFill.INSERT)
    private Long createBy;
    /**
     * 创建时间
     */
    @Schema(description = "创建时间",name="createTime",implementation = LocalDateTime.class)
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    /**
     * 更新者
     */
    @Schema(description = "更新者",name="updateBy",implementation = Long.class)
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updateBy;
    /**
     * 更新时间
     */
    @Schema(description = "更新时间",name="updateTime",implementation = LocalDateTime.class)
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
