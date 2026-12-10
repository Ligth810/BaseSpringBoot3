package com.example.baseData.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.baseData.bo.GetFjPageListBo;
import com.example.baseData.service.HousingPriceService;
import com.example.baseData.vo.GetFjxqByIdVo;
import com.example.common.core.domain.R;
import com.example.common.core.utils.BeanCopyUtils;
import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.log.enums.LogRateEnum;
import com.example.common.mybatisPlus.page.PageParam;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * (HousingPrice)表控制层
 *
 * @author 黄家力
 * @since 2026-11-15 23:55:21
 */
@RestController
@RequestMapping("housingPrice")
@Tag(name = "房价数据", description = "房价数据接口")
public class HousingPriceController {

    @Autowired
    private HousingPriceService housingPriceService;

    @PostMapping("/getFjPageList")
    @Operation(summary = "获取房价数据列表")
    @Log(title = "房价数据", businessType=BusinessType.SELECT,logRate= LogRateEnum.INFO)
    public R<Page<GetFjxqByIdVo>> getFjPageList(@Valid @RequestBody GetFjPageListBo bo) {
        PageParam pageParam = BeanCopyUtils.copy(bo, new PageParam());
        return R.ok(housingPriceService.getFjPageList(pageParam, bo));
    }
}
