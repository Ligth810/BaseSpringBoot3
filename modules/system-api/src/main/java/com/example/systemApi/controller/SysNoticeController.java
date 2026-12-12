package com.example.systemApi.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.api.domain.bo.PushPayloadDTO;
import com.example.api.service.MessageService;
import com.example.common.core.domain.R;
import com.example.common.core.enums.PushSourceEnum;
import com.example.common.core.enums.PushTypeEnum;
import com.example.common.idempotent.annotation.RepeatSubmit;
import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.systemApi.bo.notice.GetNoticeListBo;
import com.example.systemApi.bo.notice.SysNoticeBo;
import com.example.systemApi.service.ISysNoticeService;
import com.example.systemApi.vo.notice.NoticeStatusVo;
import com.example.systemApi.vo.notice.NoticeTypeVo;
import com.example.systemApi.vo.notice.SysNoticeVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/notice")
@Tag(name = "通知公告")
public class SysNoticeController {

    private final ISysNoticeService noticeService;
    private final MessageService messageService;

    @PostMapping("/list")
    @Operation(summary = "查询通知公告列表")
    @Log(title = "通知公告", businessType = BusinessType.SELECT, isSaveResponseData = false)
    public R<Page<SysNoticeVo>> list(@Valid @RequestBody GetNoticeListBo bo) {
        return R.ok(noticeService.selectPageNoticeList(bo));
    }

    @PostMapping(value = "/getNoticeByNoticeId")
    @Operation(summary = "根据通知公告ID查询通知公告详情")
    @Parameters({
            @Parameter(name = "noticeId", description = "通知ID", required = true)
    })
    @Log(title = "通知公告", businessType = BusinessType.SELECT)
    public R<SysNoticeVo> getInfo(Long noticeId) {
        return R.ok(noticeService.selectNoticeById(noticeId));
    }

    @RepeatSubmit()
    @PostMapping("/addNotice")
    @Operation(summary = "新增通知公告")
    @Log(title = "通知公告", businessType = BusinessType.INSERT)
    public R<Void> add(@Valid @RequestBody SysNoticeBo notice) {
        int rows = noticeService.insertNotice(notice);
        if (rows <= 0) {
            return R.fail();
        }
        if(notice.getStatus() == 0) {
            String type;
            if(notice.getNoticeType() ==1){
                type="通知";
            }else if(notice.getNoticeType() ==2){
                type="公告";
            }else{
                return R.fail("公告类型错误");
            }
            Map<String, Object> data = new HashMap<>(4);
            data.put("noticeType", notice.getNoticeType());
            data.put("noticeTypeLabel", type);
            data.put("noticeTitle", notice.getNoticeTitle());
            data.put("noticeId", notice.getNoticeId());
            data.put("noticeContent", notice.getNoticeContent());
            data.put("status", notice.getStatus());
            messageService.publishAll(PushPayloadDTO.of(
                PushTypeEnum.NOTICE,
                PushSourceEnum.NOTICE,
                "[" + type + "] " + notice.getNoticeTitle(),
                data,
                "/notice/addNotice?noticeId=" + notice.getNoticeId()
            ));
        }
        return R.ok();
    }

    @RepeatSubmit()
    @PostMapping("/editNotice")
    @Operation(summary = "编辑通知公告")
    @Log(title = "通知公告", businessType = BusinessType.UPDATE)
    public R<Void> edit(@Validated @RequestBody SysNoticeBo notice) {
        int rows = noticeService.updateNotice(notice);
        if (rows <= 0) {
            return R.fail();
        }
        if(notice.getStatus() == 0) {
            String type;
            if (notice.getNoticeType() == 1) {
                type = "通知";
            } else if (notice.getNoticeType() == 2) {
                type = "公告";
            } else {
                return R.fail("公告类型错误");
            }
            Map<String, Object> data = new HashMap<>(4);
            data.put("noticeType", notice.getNoticeType());
            data.put("noticeTypeLabel", type);
            data.put("noticeTitle", notice.getNoticeTitle());
            data.put("noticeId", notice.getNoticeId());
            data.put("noticeContent", notice.getNoticeContent());
            data.put("status", notice.getStatus());
            messageService.publishAll(PushPayloadDTO.of(
                    PushTypeEnum.NOTICE,
                    PushSourceEnum.NOTICE,
                    "[" + type + "] " + notice.getNoticeTitle(),
                    data,
                    "/notice/editNotice?noticeId=" + notice.getNoticeId()
            ));
        }
        return R.ok();
    }

    @PostMapping("/removeNoticeById")
    @Operation(summary = "删除通知公告")
    @Parameters({
            @Parameter(name = "noticeId", description = "通知ID", required = true)
    })
    @Log(title = "通知公告", businessType = BusinessType.DELETE)
    public R<Void> remove(Long noticeId) {
        return R.ok(noticeService.deleteNoticeById(noticeId));
    }

    @PostMapping("/removeNoticeByIds")
    @Operation(summary = "批量删除通知公告")
    @Parameters({
            @Parameter(name = "noticeIds", description = "通知ID串", required = true)
    })
    @Log(title = "通知公告", businessType = BusinessType.DELETE)
    public R<Void> remove(@RequestBody List<Long> noticeIds) {
        return R.ok(noticeService.deleteNoticeByIds(noticeIds));
    }

    @PostMapping("/getNoticeTypeList")
    @Operation(summary = "查询通知公告类型列表")
    @Log(title = "通知公告", businessType = BusinessType.SELECT)
    public R<List<NoticeTypeVo>> getNoticeTypeList() {
        List<NoticeTypeVo> list = new ArrayList<>();
        list.add(new NoticeTypeVo(1L, "通知"));
        list.add(new NoticeTypeVo(2L, "公告"));
        return R.ok(list);
    }

    @PostMapping("/getNoticeStatusList")
    @Operation(summary = "查询通知公告状态列表")
    @Log(title = "通知公告", businessType = BusinessType.SELECT)
    public R<List<NoticeStatusVo>> getNoticeStatusList() {
        List<NoticeStatusVo> list = new ArrayList<>();
        list.add(new NoticeStatusVo(0L, "正常"));
        list.add(new NoticeStatusVo(1L, "关闭"));
        return R.ok(list);
    }
}
