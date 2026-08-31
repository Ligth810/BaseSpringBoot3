package com.example.user.pojo.vo.fastApi;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

@Data
@Schema(description = "加法结果")
public class addVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "加数a")
    private Double a;

    @Schema(description = "加数b")
    private Double b;

    @Schema(description = "结果")
    private Double result;
}