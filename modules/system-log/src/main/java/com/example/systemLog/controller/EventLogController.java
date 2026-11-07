package com.example.systemLog.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.common.core.domain.R;
import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.systemLog.mapper.EventLogMapper;
import com.example.systemLog.pojo.dto.eventLog.GetEventLogPageListDto;
import com.example.systemLog.pojo.vo.eventLog.GetEventLogPageListVo;
import com.example.systemLog.pojo.vo.eventLog.MostPopularAreaVO;
import com.example.systemLog.service.EventLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/log")
@Tag(name = "日志管理")
public class EventLogController {

    @Autowired
    private EventLogMapper eventLogMapper;

    @Autowired
    private EventLogService eventLogService;

    @PostMapping("/getLogPageList")
    @Operation(summary = "获取日志列表")
    @Log(title = "获取日志列表", businessType = BusinessType.SELECT)
    public R<IPage<GetEventLogPageListVo>> getLogPageList(@Validated @RequestBody GetEventLogPageListDto dto) {
        IPage<GetEventLogPageListVo> page = eventLogService.getEventLogPageList(dto);
        return R.ok(page);
    }

    @PostMapping("/getMostPopularArea")
    @Operation(summary = "获取最受欢迎的地区")
    @Log(title = "获取最受欢迎的地区", businessType = BusinessType.SELECT)
    public R<List<MostPopularAreaVO>> getMostPopularArea() {
        List<MostPopularAreaVO> list = eventLogMapper.getMostPopularArea();
        return R.ok(list);
    }

    @PostMapping("/getPredictCount")
    @Operation(summary = "获取预测次数")
    @Log(title = "获取预测次数", businessType = BusinessType.SELECT)
    public R<Integer> getPredictCount() {
        Integer count = eventLogMapper.getPredictCount();
        return R.ok(count);
    }
}
