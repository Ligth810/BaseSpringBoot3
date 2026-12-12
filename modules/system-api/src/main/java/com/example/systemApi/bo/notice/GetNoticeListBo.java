package com.example.systemApi.bo.notice;

import com.example.common.mybatisPlus.page.PageParam;
import com.example.systemApi.entity.SysNoticeEntity;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
@AutoMapper(target = SysNoticeEntity.class, reverseConvertGenerate = false)
@Schema(description = "获取通知公告列表业务对象")
public class GetNoticeListBo extends PageParam implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "公告标题")
    private String noticeTitle;

    @Schema(description = "公告类型")
    private Long noticeType;

    @Schema(description = "公告状态")
    private Long status;

    @Schema(description = "创建人名称")
    private String createByName;
}
