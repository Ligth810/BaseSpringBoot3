package com.example.user.pojo.dto.user;

import com.example.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "查询用户列表参数类")
public class SelectUserListDto extends PageParam {

    private static final long serialVersionUID = -1L;

    @Schema(description = "关键字")
    private String keyword;
}
