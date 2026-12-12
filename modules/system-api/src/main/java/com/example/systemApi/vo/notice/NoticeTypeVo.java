package com.example.systemApi.vo.notice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.io.Serializable;

@Data
@AllArgsConstructor
@Schema(description = "通知类型")
public class NoticeTypeVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "通知类型")
    private Long noticeType;

    @Schema(description = "通知类型名称")
    private String noticeTypeName;
}
