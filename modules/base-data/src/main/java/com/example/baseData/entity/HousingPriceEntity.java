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
@TableName(value = "housing_price" )
@Schema(description = "")
public class HousingPriceEntity implements Serializable {

    private static final long serialVersionUID = 942992081683160140L;
    
    /**
     * 主键
     */
    @Schema(description = "主键",name="id",implementation = Long.class)
    @TableId
    private Long id;
    /**
     * 区域id
     */
    @Schema(description = "区域id",name="regionId",implementation = Long.class)
    private Long regionId;
    /**
     * 年份
     */
    @Schema(description = "年份",name="year",implementation = Integer.class)
    private Integer year;
    /**
     * 月份
     */
    @Schema(description = "月份",name="month",implementation = Integer.class)
    private Integer month;
    /**
     * 房价
     */
    @Schema(description = "房价",name="price",implementation = Integer.class)
    private Integer price;
    /**
     * 环比
     */
    @Schema(description = "环比",name="changeRate",implementation = Double.class)
    private Double changeRate;
    /**
     * 逻辑删除标识，0未删除，1已删除
     */
    @Schema(description = "逻辑删除标识，0未删除，1已删除",name="deleted",implementation = Long.class)
    private Long deleted;
}
