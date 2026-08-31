package com.example.apiUtils.upload;

import com.example.common.core.domain.R;
import com.example.common.core.utils.oss.AliOssUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/upload")
@Tag(name = "文件上传", description = "文件上传")
public class FileUploadController {

    @PostMapping("/upload")
    @Operation(summary = "上传文件")
    public R<String> upload(@RequestParam("file") MultipartFile file) throws Exception {
        // 上传文件
        String originalFilename= file.getOriginalFilename();
        // 防止文件名重复
        String fileName = UUID.randomUUID().toString() + originalFilename.substring(originalFilename.lastIndexOf("."));
        // 上传到阿里云oss
        String url = AliOssUtil.uploadFile(fileName, file.getInputStream());
        //file.transferTo(new File("C:\\Users\\HJL\\Desktop\\imgs\\"+fileName));
        return R.ok(url);
    }
}
