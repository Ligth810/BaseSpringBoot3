package com.example.user.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "user_type" )
@Schema(description = "用户类型表")
public class UserTypeEntity implements Serializable {

    private static final long serialVersionUID = 781344953619182405L;

    /**
     * 类型代码
     */
    @Schema(description = "类型代码",name="typeDm",implementation = Long.class)
    @TableId
    private Long typeDm;
    /**
     * ID
     */
    @Schema(description = "ID",name="id",implementation = Long.class)
    private Long id;
    /**
     * 类型名称
     */
    @Schema(description = "类型名称",name="typeName",implementation = String.class)
    private String typeName;
}
