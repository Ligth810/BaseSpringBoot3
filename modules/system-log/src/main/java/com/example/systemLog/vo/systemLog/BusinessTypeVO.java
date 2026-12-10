package com.example.systemLog.vo.systemLog;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "业务类型VO")
public class BusinessTypeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "业务类型编码")
    private String code;

    @Schema(description = "业务类型名称")
    private String name;
}
