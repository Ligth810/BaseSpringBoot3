package com.example.systemApi.bo.mail;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.Map;

/**
 * 邮件模板渲染预览业务对象
 */
@Data
@Schema(description = "邮件模板渲染预览请求参数")
public class MailTemplateRenderBo {

    @Schema(description = "模板编码")
    @NotBlank(message = "模板编码不能为空")
    private String templateCode;

    @Schema(description = "模板占位符参数（key 对应模板中的 ${key}）")
    private Map<String, String> params;
}
