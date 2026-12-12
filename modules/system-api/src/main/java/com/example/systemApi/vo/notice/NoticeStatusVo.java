package com.example.systemApi.vo.notice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.io.Serializable;

@Data
@AllArgsConstructor
@Schema(description = "通知状态")
public class NoticeStatusVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "通知状态")
    private Long noticeStatus;

    @Schema(description = "通知状态名称")
    private String noticeStatusName;
}
