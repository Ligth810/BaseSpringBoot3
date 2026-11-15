package com.example.baseData.entity;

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
@TableName(value = "base_region" )
@Schema(description = "区域表")
public class BaseRegionEntity implements Serializable {

    private static final long serialVersionUID = -78820733592163117L;

    @Schema(description = "主键",name="id",implementation = Long.class)
    @TableId
    private Long id;
    /**
     * 省
     */
    @Schema(description = "省",name="province",implementation = String.class)
    private String province;
    /**
     * 市
     */
    @Schema(description = "市",name="city",implementation = String.class)
    private String city;
    /**
     * 县区
     */
    @Schema(description = "县区",name="county",implementation = String.class)
    private String county;
    /**
     * 区域
     */
    @Schema(description = "区域",name="town",implementation = String.class)
    private String town;
    /**
     * URL
     */
    @Schema(description = "URL",name="url",implementation = String.class)
    private String url;
    /**
     * 逻辑删除：0未删除，1已删除
     */
    @Schema(description = "逻辑删除：0未删除，1已删除",name="deleted",implementation = Long.class)
    private Long deleted;
}
