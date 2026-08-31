package com.example.user.pojo.vo.fastApi;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

@Data
@Schema(description = "环境检查结果")
public class EnvCheckVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "服务是否可用")
    private Boolean available;

    @Schema(description = "服务状态信息")
    private String message;

    public static EnvCheckVo success(String message) {
        EnvCheckVo response = new EnvCheckVo();
        response.setAvailable(true);
        response.setMessage(message);
        return response;
    }

    public static EnvCheckVo error(String message) {
        EnvCheckVo response = new EnvCheckVo();
        response.setAvailable(false);
        response.setMessage(message);
        return response;
    }
}