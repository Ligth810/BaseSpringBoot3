package com.example.systemApi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 邮件模板实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "sys_mail_template")
@Schema(description = "邮件模板实体")
public class SysMailTemplateEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键", name = "id", implementation = Long.class)
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 模板编码
     */
    @Schema(description = "模板编码（唯一）", name = "templateCode", implementation = String.class)
    private String templateCode;
    /**
     * 模板名称
     */
    @Schema(description = "模板名称", name = "templateName", implementation = String.class)
    private String templateName;
    /**
     * 发送场景
     */
    @Schema(description = "发送场景（对应 EmailBusinessType 常量）", name = "businessType", implementation = String.class)
    private String businessType;
    /**
     * 邮件主题
     */
    @Schema(description = "邮件主题（支持 ${xxx} 占位符）", name = "subject", implementation = String.class)
    private String subject;
    /**
     * 邮件正文
     */
    @Schema(description = "邮件正文HTML（支持 ${xxx} 占位符）", name = "content", implementation = String.class)
    private String content;
    /**
     * 参数名说明
     */
    @Schema(description = "参数名说明（逗号分隔，如 code,operation）", name = "params", implementation = String.class)
    private String params;
    /**
     * 状态
     */
    @Schema(description = "状态（0启用 1停用）", name = "status", implementation = Integer.class)
    private Integer status;
    /**
     * 备注
     */
    @Schema(description = "备注", name = "remark", implementation = String.class)
    private String remark;
    /**
     * 创建时间
     */
    @Schema(description = "创建时间", name = "createTime", implementation = LocalDateTime.class)
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    @Schema(description = "更新时间", name = "updateTime", implementation = LocalDateTime.class)
    private LocalDateTime updateTime;
}
