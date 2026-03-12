package com.example.user.pojo.dto.fastApi;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

@Data
@Schema(description = "加法请求Dto")
public class addDto implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "加数a")
    private Double a;

    @Schema(description = "加数b")
    private Double b;
}