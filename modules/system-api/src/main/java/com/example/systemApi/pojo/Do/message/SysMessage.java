package com.example.systemApi.pojo.Do.message;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息记录表 sys_message
 */
@Data
@TableName("sys_message")
public class SysMessage{

    /**
     * 消息ID
     */
    @TableId(value = "message_id")
    private Long messageId;

    /**
     * 消息分组
     */
    private String category;

    /**
     * 消息类型
     */
    private String type;

    /**
     * 消息来源
     */
    private String source;

    /**
     * 标题
     */
    private String title;

    /**
     * 摘要消息
     */
    private String message;

    /**
     * 详细内容
     */
    private String content;

    /**
     * 扩展数据 JSON
     */
    private String dataJson;

    /**
     * 前端跳转路径
     */
    private String path;

    /**
     * 目标用户ID串，0 表示全局
     */
    private String sendUserIds;

    /**
     * 创建者
     */
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新者
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
