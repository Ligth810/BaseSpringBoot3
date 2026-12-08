package com.example.systemApi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "search" )
@Schema(description = "搜索历史表")
public class SearchEntity implements Serializable {

    private static final long serialVersionUID = -30860605242176541L;
    
    /**
     * 主键ID
     */
    @Schema(description = "主键ID",name="id",implementation = Long.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 用户ID
     */
    @Schema(description = "用户ID",name="userId",implementation = Long.class)
    private Long userId;
    /**
     * 关键字
     */
    @Schema(description = "关键字",name="keyword",implementation = String.class)
    private String keyword;
    /**
     * 菜单
     */
    @Schema(description = "菜单",name="menu",implementation = String.class)
    private String menu;
}
