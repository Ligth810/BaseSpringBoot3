package com.example.systemLog.vo.systemLog;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "状态")
public class StatusVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "状态描述")
    private String msg;
}
