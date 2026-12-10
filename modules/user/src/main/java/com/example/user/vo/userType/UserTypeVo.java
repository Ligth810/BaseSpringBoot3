package com.example.user.vo.userType;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "系统用户类型")
public class UserTypeVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "类型代码")
    private Long typeDm;

    @Schema(description = "类型名称")
    private String typeName;
}
