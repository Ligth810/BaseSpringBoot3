package com.example.baseData.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.baseData.bo.GetFjPageListBo;
import com.example.baseData.service.HousingPriceService;
import com.example.baseData.vo.GetFjxqByIdVo;
import com.example.common.core.domain.R;
import com.example.common.core.utils.BeanCopyUtils;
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
    public R<Page<GetFjxqByIdVo>> getFjPageList(@Valid @RequestBody GetFjPageListBo dto) {
        PageParam pageParam = BeanCopyUtils.copy(dto, new PageParam());
        return R.ok(housingPriceService.getFjPageList(pageParam, dto));
    }
}
