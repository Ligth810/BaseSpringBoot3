package com.example.systemApi.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "sys_notice" )
@Schema(description = "通知公告表")
public class SysNoticeEntity implements Serializable {

    private static final long serialVersionUID = 134330994458112033L;
    
    /**
     * 公告ID
     */
    @Schema(description = "公告ID",name="noticeId",implementation = Long.class)
    @TableId(value = "notice_id",type = IdType.ASSIGN_ID)
    private Long noticeId;
    /**
     * 公告标题
     */
    @Schema(description = "公告标题",name="noticeTitle",implementation = String.class)
    private String noticeTitle;
    /**
     * 公告类型（1通知 2公告）
     */
    @Schema(description = "公告类型（1通知 2公告）",name="noticeType",implementation = Long.class)
    private Long noticeType;
    /**
     * 公告内容
     */
    @Schema(description = "公告内容",name="noticeContent",implementation = String.class)
    private String noticeContent;
    /**
     * 公告状态（0正常 1关闭）
     */
    @Schema(description = "公告状态（0正常 1关闭）",name="status",implementation = Long.class)
    private Long status;
    /**
     * 创建者
     */
    @Schema(description = "创建者",name="createBy",implementation = Long.class)
    private Long createBy;
    /**
     * 创建时间
     */
    @Schema(description = "创建时间",name="createTime",implementation = LocalDateTime.class)
    private LocalDateTime createTime;
    /**
     * 更新者
     */
    @Schema(description = "更新者",name="updateBy",implementation = Long.class)
    private Long updateBy;
    /**
     * 更新时间
     */
    @Schema(description = "更新时间",name="updateTime",implementation = LocalDateTime.class)
    private LocalDateTime updateTime;
    /**
     * 备注
     */
    @Schema(description = "备注",name="remark",implementation = String.class)
    private String remark;
}
